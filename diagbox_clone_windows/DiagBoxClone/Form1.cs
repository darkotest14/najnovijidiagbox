using System.IO.Ports;
using Newtonsoft.Json;
using System.Text;

namespace DiagBoxClone
{
    public partial class MainForm : Form
    {
        private SerialPort? serialPort;
        private List<Pid> pids = new List<Pid>();
        private List<Dtc> dtcs = new List<Dtc>();
        private bool isLiveDataActive = false;
        private System.Windows.Forms.Timer liveDataTimer = new System.Windows.Forms.Timer();

        public MainForm()
        {
            InitializeComponent();
            InitializeApplication();
        }

        private void InitializeApplication()
        {
            // Load diagnostic data
            LoadDiagnosticData();

            // Setup UI
            SetupUI();

            // Setup timer for live data
            liveDataTimer.Interval = 1000; // 1 second
            liveDataTimer.Tick += LiveDataTimer_Tick;
        }

        private void LoadDiagnosticData()
        {
            try
            {
                // Load PIDs
                if (File.Exists("data/pids.json"))
                {
                    string pidJson = File.ReadAllText("data/pids.json");
                    pids = JsonConvert.DeserializeObject<List<Pid>>(pidJson) ?? new List<Pid>();
                    UpdatePidList();
                }

                // Load DTCs
                if (File.Exists("data/dtcs.json"))
                {
                    string dtcJson = File.ReadAllText("data/dtcs.json");
                    dtcs = JsonConvert.DeserializeObject<List<Dtc>>(dtcJson) ?? new List<Dtc>();
                    UpdateDtcList();
                }
            }
            catch (Exception ex)
            {
                MessageBox.Show($"Error loading diagnostic data: {ex.Message}", "Error", MessageBoxButtons.OK, MessageBoxIcon.Error);
            }
        }

        private void SetupUI()
        {
            // Populate COM port list
            var ports = SerialPort.GetPortNames();
            comboBoxComPort.Items.AddRange(ports);
            if (ports.Length > 0)
            {
                comboBoxComPort.SelectedIndex = 0;
            }

            // Setup vehicle selection
            comboBoxMake.Items.AddRange(new string[] { "Peugeot", "Citroen", "DS" });
            comboBoxModel.Items.AddRange(new string[] { "Select make first" });
            comboBoxYear.Items.AddRange(Enumerable.Range(2000, 25).Select(x => x.ToString()).ToArray());

            // Setup data grids
            SetupPidGrid();
            SetupDtcGrid();
            SetupActuatorList();
        }

        private void SetupPidGrid()
        {
            dataGridViewPids.AutoGenerateColumns = false;
            dataGridViewPids.Columns.Clear();
            dataGridViewPids.Columns.Add("Id", "PID");
            dataGridViewPids.Columns.Add("Name", "Name");
            dataGridViewPids.Columns.Add("Value", "Value");
            dataGridViewPids.Columns.Add("Unit", "Unit");
        }

        private void SetupDtcGrid()
        {
            dataGridViewDtcs.AutoGenerateColumns = false;
            dataGridViewDtcs.Columns.Clear();
            dataGridViewDtcs.Columns.Add("Code", "Code");
            dataGridViewDtcs.Columns.Add("Description", "Description");
        }

        private void SetupActuatorList()
        {
            var actuators = new[]
            {
                new { Name = "Fuel Pump Test", Command = "2F012301" },
                new { Name = "Injector Test", Command = "2F012401" },
                new { Name = "EGR Valve Test", Command = "2F012501" },
                new { Name = "Throttle Body Test", Command = "2F012601" },
                new { Name = "DPF Regeneration", Command = "2F012701" },
                new { Name = "EGR Valve Learning", Command = "2F012801" }
            };

            listBoxActuators.DataSource = actuators;
            listBoxActuators.DisplayMember = "Name";
        }

        private void UpdatePidList()
        {
            dataGridViewPids.Rows.Clear();
            foreach (var pid in pids)
            {
                dataGridViewPids.Rows.Add(pid.Id, pid.Name, "", pid.Unit ?? "");
            }
        }

        private void UpdateDtcList()
        {
            dataGridViewDtcs.Rows.Clear();
            foreach (var dtc in dtcs)
            {
                dataGridViewDtcs.Rows.Add(dtc.Code, dtc.Description);
            }
        }

        private void buttonConnect_Click(object sender, EventArgs e)
        {
            if (serialPort?.IsOpen == true)
            {
                Disconnect();
            }
            else
            {
                Connect();
            }
        }

        private void Connect()
        {
            try
            {
                if (comboBoxComPort.SelectedItem == null)
                {
                    MessageBox.Show("Please select a COM port.", "Error", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                    return;
                }

                string portName = comboBoxComPort.SelectedItem.ToString() ?? "COM1";
                serialPort = new SerialPort(portName, 9600, Parity.None, 8, StopBits.One);
                serialPort.ReadTimeout = 1000;
                serialPort.WriteTimeout = 1000;
                serialPort.Open();

                buttonConnect.Text = "Disconnect";
                labelStatus.Text = $"Connected to {portName}";
                groupBoxConnection.Enabled = false;
            }
            catch (Exception ex)
            {
                MessageBox.Show($"Error connecting to device: {ex.Message}", "Error", MessageBoxButtons.OK, MessageBoxIcon.Error);
            }
        }

        private void Disconnect()
        {
            try
            {
                serialPort?.Close();
                serialPort = null;
                buttonConnect.Text = "Connect";
                labelStatus.Text = "Disconnected";
                groupBoxConnection.Enabled = true;
            }
            catch (Exception ex)
            {
                MessageBox.Show($"Error disconnecting: {ex.Message}", "Error", MessageBoxButtons.OK, MessageBoxIcon.Error);
            }
        }

        private void buttonStartLiveData_Click(object sender, EventArgs e)
        {
            if (serialPort?.IsOpen != true)
            {
                MessageBox.Show("Please connect to device first.", "Error", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return;
            }

            isLiveDataActive = true;
            liveDataTimer.Start();
            buttonStartLiveData.Enabled = false;
            buttonStopLiveData.Enabled = true;
            labelStatus.Text = "Live data polling started";
        }

        private void buttonStopLiveData_Click(object sender, EventArgs e)
        {
            isLiveDataActive = false;
            liveDataTimer.Stop();
            buttonStartLiveData.Enabled = true;
            buttonStopLiveData.Enabled = false;
            labelStatus.Text = "Live data polling stopped";
        }

        private void LiveDataTimer_Tick(object? sender, EventArgs e)
        {
            if (!isLiveDataActive || serialPort?.IsOpen != true) return;

            // In a real implementation, this would send PID requests and update values
            UpdateLiveData();
        }

        private void UpdateLiveData()
        {
            // Simulate live data updates
            Random rand = new Random();
            for (int i = 0; i < dataGridViewPids.Rows.Count; i++)
            {
                var row = dataGridViewPids.Rows[i];
                if (row.Cells[2].Value == null || row.Cells[2].Value.ToString() == "")
                {
                    // Generate a random value for demonstration
                    int value = rand.Next(0, 5000);
                    string unit = row.Cells[3].Value?.ToString() ?? "";
                    row.Cells[2].Value = $"{value} {unit}".Trim();
                }
                else
                {
                    // Update existing value
                    string currentValue = row.Cells[2].Value.ToString() ?? "";
                    if (int.TryParse(currentValue.Split(' ')[0], out int current))
                    {
                        int newValue = current + rand.Next(-100, 100);
                        string unit = row.Cells[3].Value?.ToString() ?? "";
                        row.Cells[2].Value = $"{newValue} {unit}".Trim();
                    }
                }
            }
        }

        private void listBoxActuators_DoubleClick(object sender, EventArgs e)
        {
            if (listBoxActuators.SelectedItem == null) return;

            var actuator = listBoxActuators.SelectedItem;
            var commandProperty = actuator.GetType().GetProperty("Command");
            if (commandProperty != null)
            {
                string command = commandProperty.GetValue(actuator)?.ToString() ?? "";

                if (serialPort?.IsOpen == true)
                {
                    try
                    {
                        // Send the actuator command
                        byte[] commandBytes = HexStringToByteArray(command);
                        serialPort.Write(commandBytes, 0, commandBytes.Length);
                        labelStatus.Text = $"Sent command: {command}";

                        // Handle specific actuator processes
                        if (command.Contains("2F0127")) // DPF Regeneration
                        {
                            labelStatus.Text += " - DPF regeneration started";
                        }
                        else if (command.Contains("2F0128")) // EGR Learning
                        {
                            labelStatus.Text += " - EGR learning started";
                        }
                    }
                    catch (Exception ex)
                    {
                        MessageBox.Show($"Error sending command: {ex.Message}", "Error", MessageBoxButtons.OK, MessageBoxIcon.Error);
                    }
                }
                else
                {
                    MessageBox.Show("Please connect to device first.", "Error", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                }
            }
        }

        private byte[] HexStringToByteArray(string hex)
        {
            hex = hex.Replace(" ", "").Replace("\n", "").Replace("\r", "");
            int NumberChars = hex.Length;
            byte[] bytes = new byte[NumberChars / 2];
            for (int i = 0; i < NumberChars; i += 2)
                bytes[i / 2] = Convert.ToByte(hex.Substring(i, 2), 16);
            return bytes;
        }

        private void buttonReadDtcs_Click(object sender, EventArgs e)
        {
            if (serialPort?.IsOpen != true)
            {
                MessageBox.Show("Please connect to device first.", "Error", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return;
            }

            try
            {
                // Send DTC read command (mode 03)
                byte[] command = new byte[] { 0x03, 0x0D }; // Mode 03 + CR
                serialPort.Write(command, 0, command.Length);

                // In a real implementation, this would read the response
                labelStatus.Text = "DTCs read successfully";
            }
            catch (Exception ex)
            {
                MessageBox.Show($"Error reading DTCs: {ex.Message}", "Error", MessageBoxButtons.OK, MessageBoxIcon.Error);
            }
        }

        private void buttonClearDtcs_Click(object sender, EventArgs e)
        {
            if (serialPort?.IsOpen != true)
            {
                MessageBox.Show("Please connect to device first.", "Error", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return;
            }

            DialogResult result = MessageBox.Show(
                "Are you sure you want to clear all DTCs? This action cannot be undone.",
                "Confirm Clear DTCs",
                MessageBoxButtons.YesNo,
                MessageBoxIcon.Question);

            if (result == DialogResult.Yes)
            {
                try
                {
                    // Send DTC clear command (mode 04)
                    byte[] command = new byte[] { 0x04, 0x0D }; // Mode 04 + CR
                    serialPort.Write(command, 0, command.Length);

                    labelStatus.Text = "DTCs cleared successfully";
                }
                catch (Exception ex)
                {
                    MessageBox.Show($"Error clearing DTCs: {ex.Message}", "Error", MessageBoxButtons.OK, MessageBoxIcon.Error);
                }
            }
        }

        private void comboBoxMake_SelectedIndexChanged(object sender, EventArgs e)
        {
            // Update models based on selected make
            string selectedMake = comboBoxMake.SelectedItem?.ToString() ?? "";
            comboBoxModel.Items.Clear();

            var models = selectedMake switch
            {
                "Peugeot" => new[] { "208", "308", "3008", "5008", "508", "Partner" },
                "Citroen" => new[] { "C3", "C4", "C5", "C6", "Berlingo", "Jumpy" },
                "DS" => new[] { "3", "4", "5", "7 Crossback" },
                _ => new[] { "Select make first" }
            };

            comboBoxModel.Items.AddRange(models);
            if (models.Length > 0)
            {
                comboBoxModel.SelectedIndex = 0;
            }
        }

        protected override void OnFormClosing(FormClosingEventArgs e)
        {
            Disconnect();
            base.OnFormClosing(e);
        }
    }

    public class Pid
    {
        public string Id { get; set; } = "";
        public string Name { get; set; } = "";
        public string? Unit { get; set; }
        public string? Formula { get; set; }
        public string? Source { get; set; }
    }

    public class Dtc
    {
        public string Code { get; set; } = "";
        public string Description { get; set; } = "";
        public string? Source { get; set; }
    }
}