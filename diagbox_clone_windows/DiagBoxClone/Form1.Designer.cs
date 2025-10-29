namespace DiagBoxClone
{
    partial class MainForm
    {
        /// <summary>
        ///  Required designer variable.
        /// </summary>
        private System.ComponentModel.IContainer components = null;

        /// <summary>
        ///  Clean up any resources being used.
        /// </summary>
        /// <param name="disposing">true if managed resources should be disposed; otherwise, false.</param>
        protected override void Dispose(bool disposing)
        {
            if (disposing && (components != null))
            {
                components.Dispose();
            }
            base.Dispose(disposing);
        }

        #region Windows Form Designer generated code

        /// <summary>
        ///  Required method for Designer support - do not modify
        ///  the contents of this method with the code editor.
        /// </summary>
        private void InitializeComponent()
        {
            this.tabControlMain = new System.Windows.Forms.TabControl();
            this.tabPageVehicle = new System.Windows.Forms.TabPage();
            this.groupBoxVehicle = new System.Windows.Forms.GroupBox();
            this.comboBoxYear = new System.Windows.Forms.ComboBox();
            this.label3 = new System.Windows.Forms.Label();
            this.comboBoxModel = new System.Windows.Forms.ComboBox();
            this.label2 = new System.Windows.Forms.Label();
            this.comboBoxMake = new System.Windows.Forms.ComboBox();
            this.label1 = new System.Windows.Forms.Label();
            this.tabPageConnection = new System.Windows.Forms.TabPage();
            this.groupBoxConnection = new System.Windows.Forms.GroupBox();
            this.buttonConnect = new System.Windows.Forms.Button();
            this.comboBoxComPort = new System.Windows.Forms.ComboBox();
            this.label4 = new System.Windows.Forms.Label();
            this.tabPageLiveData = new System.Windows.Forms.TabPage();
            this.buttonStopLiveData = new System.Windows.Forms.Button();
            this.buttonStartLiveData = new System.Windows.Forms.Button();
            this.dataGridViewPids = new System.Windows.Forms.DataGridView();
            this.tabPageDtcs = new System.Windows.Forms.TabPage();
            this.buttonClearDtcs = new System.Windows.Forms.Button();
            this.buttonReadDtcs = new System.Windows.Forms.Button();
            this.dataGridViewDtcs = new System.Windows.Forms.DataGridView();
            this.tabPageActuators = new System.Windows.Forms.TabPage();
            this.listBoxActuators = new System.Windows.Forms.ListBox();
            this.labelStatus = new System.Windows.Forms.Label();
            this.tabControlMain.SuspendLayout();
            this.tabPageVehicle.SuspendLayout();
            this.groupBoxVehicle.SuspendLayout();
            this.tabPageConnection.SuspendLayout();
            this.groupBoxConnection.SuspendLayout();
            this.tabPageLiveData.SuspendLayout();
            ((System.ComponentModel.ISupportInitialize)(this.dataGridViewPids)).BeginInit();
            this.tabPageDtcs.SuspendLayout();
            ((System.ComponentModel.ISupportInitialize)(this.dataGridViewDtcs)).BeginInit();
            this.tabPageActuators.SuspendLayout();
            this.SuspendLayout();
            // 
            // tabControlMain
            // 
            this.tabControlMain.Controls.Add(this.tabPageVehicle);
            this.tabControlMain.Controls.Add(this.tabPageConnection);
            this.tabControlMain.Controls.Add(this.tabPageLiveData);
            this.tabControlMain.Controls.Add(this.tabPageDtcs);
            this.tabControlMain.Controls.Add(this.tabPageActuators);
            this.tabControlMain.Dock = System.Windows.Forms.DockStyle.Fill;
            this.tabControlMain.Location = new System.Drawing.Point(0, 0);
            this.tabControlMain.Name = "tabControlMain";
            this.tabControlMain.SelectedIndex = 0;
            this.tabControlMain.Size = new System.Drawing.Size(800, 500);
            this.tabControlMain.TabIndex = 0;
            // 
            // tabPageVehicle
            // 
            this.tabPageVehicle.Controls.Add(this.groupBoxVehicle);
            this.tabPageVehicle.Location = new System.Drawing.Point(4, 24);
            this.tabPageVehicle.Name = "tabPageVehicle";
            this.tabPageVehicle.Padding = new System.Windows.Forms.Padding(3);
            this.tabPageVehicle.Size = new System.Drawing.Size(792, 472);
            this.tabPageVehicle.TabIndex = 0;
            this.tabPageVehicle.Text = "Vehicle Selection";
            this.tabPageVehicle.UseVisualStyleBackColor = true;
            // 
            // groupBoxVehicle
            // 
            this.groupBoxVehicle.Controls.Add(this.comboBoxYear);
            this.groupBoxVehicle.Controls.Add(this.label3);
            this.groupBoxVehicle.Controls.Add(this.comboBoxModel);
            this.groupBoxVehicle.Controls.Add(this.label2);
            this.groupBoxVehicle.Controls.Add(this.comboBoxMake);
            this.groupBoxVehicle.Controls.Add(this.label1);
            this.groupBoxVehicle.Location = new System.Drawing.Point(20, 20);
            this.groupBoxVehicle.Name = "groupBoxVehicle";
            this.groupBoxVehicle.Size = new System.Drawing.Size(400, 200);
            this.groupBoxVehicle.TabIndex = 0;
            this.groupBoxVehicle.TabStop = false;
            this.groupBoxVehicle.Text = "Select Vehicle";
            // 
            // comboBoxYear
            // 
            this.comboBoxYear.DropDownStyle = System.Windows.Forms.ComboBoxStyle.DropDownList;
            this.comboBoxYear.FormattingEnabled = true;
            this.comboBoxYear.Location = new System.Drawing.Point(100, 100);
            this.comboBoxYear.Name = "comboBoxYear";
            this.comboBoxYear.Size = new System.Drawing.Size(200, 23);
            this.comboBoxYear.TabIndex = 5;
            // 
            // label3
            // 
            this.label3.AutoSize = true;
            this.label3.Location = new System.Drawing.Point(20, 103);
            this.label3.Name = "label3";
            this.label3.Size = new System.Drawing.Size(32, 15);
            this.label3.TabIndex = 4;
            this.label3.Text = "Year:";
            // 
            // comboBoxModel
            // 
            this.comboBoxModel.DropDownStyle = System.Windows.Forms.ComboBoxStyle.DropDownList;
            this.comboBoxModel.FormattingEnabled = true;
            this.comboBoxModel.Location = new System.Drawing.Point(100, 60);
            this.comboBoxModel.Name = "comboBoxModel";
            this.comboBoxModel.Size = new System.Drawing.Size(200, 23);
            this.comboBoxModel.TabIndex = 3;
            // 
            // label2
            // 
            this.label2.AutoSize = true;
            this.label2.Location = new System.Drawing.Point(20, 63);
            this.label2.Name = "label2";
            this.label2.Size = new System.Drawing.Size(44, 15);
            this.label2.TabIndex = 2;
            this.label2.Text = "Model:";
            // 
            // comboBoxMake
            // 
            this.comboBoxMake.DropDownStyle = System.Windows.Forms.ComboBoxStyle.DropDownList;
            this.comboBoxMake.FormattingEnabled = true;
            this.comboBoxMake.Location = new System.Drawing.Point(100, 20);
            this.comboBoxMake.Name = "comboBoxMake";
            this.comboBoxMake.Size = new System.Drawing.Size(200, 23);
            this.comboBoxMake.TabIndex = 1;
            this.comboBoxMake.SelectedIndexChanged += new System.EventHandler(this.comboBoxMake_SelectedIndexChanged);
            // 
            // label1
            // 
            this.label1.AutoSize = true;
            this.label1.Location = new System.Drawing.Point(20, 23);
            this.label1.Name = "label1";
            this.label1.Size = new System.Drawing.Size(39, 15);
            this.label1.TabIndex = 0;
            this.label1.Text = "Make:";
            // 
            // tabPageConnection
            // 
            this.tabPageConnection.Controls.Add(this.groupBoxConnection);
            this.tabPageConnection.Location = new System.Drawing.Point(4, 24);
            this.tabPageConnection.Name = "tabPageConnection";
            this.tabPageConnection.Padding = new System.Windows.Forms.Padding(3);
            this.tabPageConnection.Size = new System.Drawing.Size(792, 472);
            this.tabPageConnection.TabIndex = 1;
            this.tabPageConnection.Text = "Connection";
            this.tabPageConnection.UseVisualStyleBackColor = true;
            // 
            // groupBoxConnection
            // 
            this.groupBoxConnection.Controls.Add(this.buttonConnect);
            this.groupBoxConnection.Controls.Add(this.comboBoxComPort);
            this.groupBoxConnection.Controls.Add(this.label4);
            this.groupBoxConnection.Location = new System.Drawing.Point(20, 20);
            this.groupBoxConnection.Name = "groupBoxConnection";
            this.groupBoxConnection.Size = new System.Drawing.Size(400, 150);
            this.groupBoxConnection.TabIndex = 0;
            this.groupBoxConnection.TabStop = false;
            this.groupBoxConnection.Text = "USB Connection";
            // 
            // buttonConnect
            // 
            this.buttonConnect.Location = new System.Drawing.Point(100, 90);
            this.buttonConnect.Name = "buttonConnect";
            this.buttonConnect.Size = new System.Drawing.Size(100, 30);
            this.buttonConnect.TabIndex = 2;
            this.buttonConnect.Text = "Connect";
            this.buttonConnect.UseVisualStyleBackColor = true;
            this.buttonConnect.Click += new System.EventHandler(this.buttonConnect_Click);
            // 
            // comboBoxComPort
            // 
            this.comboBoxComPort.DropDownStyle = System.Windows.Forms.ComboBoxStyle.DropDownList;
            this.comboBoxComPort.FormattingEnabled = true;
            this.comboBoxComPort.Location = new System.Drawing.Point(100, 40);
            this.comboBoxComPort.Name = "comboBoxComPort";
            this.comboBoxComPort.Size = new System.Drawing.Size(200, 23);
            this.comboBoxComPort.TabIndex = 1;
            // 
            // label4
            // 
            this.label4.AutoSize = true;
            this.label4.Location = new System.Drawing.Point(20, 43);
            this.label4.Name = "label4";
            this.label4.Size = new System.Drawing.Size(60, 15);
            this.label4.TabIndex = 0;
            this.label4.Text = "COM Port:";
            // 
            // tabPageLiveData
            // 
            this.tabPageLiveData.Controls.Add(this.buttonStopLiveData);
            this.tabPageLiveData.Controls.Add(this.buttonStartLiveData);
            this.tabPageLiveData.Controls.Add(this.dataGridViewPids);
            this.tabPageLiveData.Location = new System.Drawing.Point(4, 24);
            this.tabPageLiveData.Name = "tabPageLiveData";
            this.tabPageLiveData.Padding = new System.Windows.Forms.Padding(3);
            this.tabPageLiveData.Size = new System.Drawing.Size(792, 472);
            this.tabPageLiveData.TabIndex = 2;
            this.tabPageLiveData.Text = "Live Data";
            this.tabPageLiveData.UseVisualStyleBackColor = true;
            // 
            // buttonStopLiveData
            // 
            this.buttonStopLiveData.Enabled = false;
            this.buttonStopLiveData.Location = new System.Drawing.Point(120, 20);
            this.buttonStopLiveData.Name = "buttonStopLiveData";
            this.buttonStopLiveData.Size = new System.Drawing.Size(100, 30);
            this.buttonStopLiveData.TabIndex = 2;
            this.buttonStopLiveData.Text = "Stop";
            this.buttonStopLiveData.UseVisualStyleBackColor = true;
            this.buttonStopLiveData.Click += new System.EventHandler(this.buttonStopLiveData_Click);
            // 
            // buttonStartLiveData
            // 
            this.buttonStartLiveData.Location = new System.Drawing.Point(10, 20);
            this.buttonStartLiveData.Name = "buttonStartLiveData";
            this.buttonStartLiveData.Size = new System.Drawing.Size(100, 30);
            this.buttonStartLiveData.TabIndex = 1;
            this.buttonStartLiveData.Text = "Start";
            this.buttonStartLiveData.UseVisualStyleBackColor = true;
            this.buttonStartLiveData.Click += new System.EventHandler(this.buttonStartLiveData_Click);
            // 
            // dataGridViewPids
            // 
            this.dataGridViewPids.AllowUserToAddRows = false;
            this.dataGridViewPids.AllowUserToDeleteRows = false;
            this.dataGridViewPids.Anchor = ((System.Windows.Forms.AnchorStyles)((((System.Windows.Forms.AnchorStyles.Top | System.Windows.Forms.AnchorStyles.Bottom) 
            | System.Windows.Forms.AnchorStyles.Left) 
            | System.Windows.Forms.AnchorStyles.Right)));
            this.dataGridViewPids.ColumnHeadersHeightSizeMode = System.Windows.Forms.DataGridViewColumnHeadersHeightSizeMode.AutoSize;
            this.dataGridViewPids.Location = new System.Drawing.Point(10, 60);
            this.dataGridViewPids.Name = "dataGridViewPids";
            this.dataGridViewPids.ReadOnly = true;
            this.dataGridViewPids.RowTemplate.Height = 25;
            this.dataGridViewPids.Size = new System.Drawing.Size(770, 400);
            this.dataGridViewPids.TabIndex = 0;
            // 
            // tabPageDtcs
            // 
            this.tabPageDtcs.Controls.Add(this.buttonClearDtcs);
            this.tabPageDtcs.Controls.Add(this.buttonReadDtcs);
            this.tabPageDtcs.Controls.Add(this.dataGridViewDtcs);
            this.tabPageDtcs.Location = new System.Drawing.Point(4, 24);
            this.tabPageDtcs.Name = "tabPageDtcs";
            this.tabPageDtcs.Padding = new System.Windows.Forms.Padding(3);
            this.tabPageDtcs.Size = new System.Drawing.Size(792, 472);
            this.tabPageDtcs.TabIndex = 3;
            this.tabPageDtcs.Text = "DTCs";
            this.tabPageDtcs.UseVisualStyleBackColor = true;
            // 
            // buttonClearDtcs
            // 
            this.buttonClearDtcs.Location = new System.Drawing.Point(120, 20);
            this.buttonClearDtcs.Name = "buttonClearDtcs";
            this.buttonClearDtcs.Size = new System.Drawing.Size(100, 30);
            this.buttonClearDtcs.TabIndex = 2;
            this.buttonClearDtcs.Text = "Clear DTCs";
            this.buttonClearDtcs.UseVisualStyleBackColor = true;
            this.buttonClearDtcs.Click += new System.EventHandler(this.buttonClearDtcs_Click);
            // 
            // buttonReadDtcs
            // 
            this.buttonReadDtcs.Location = new System.Drawing.Point(10, 20);
            this.buttonReadDtcs.Name = "buttonReadDtcs";
            this.buttonReadDtcs.Size = new System.Drawing.Size(100, 30);
            this.buttonReadDtcs.TabIndex = 1;
            this.buttonReadDtcs.Text = "Read DTCs";
            this.buttonReadDtcs.UseVisualStyleBackColor = true;
            this.buttonReadDtcs.Click += new System.EventHandler(this.buttonReadDtcs_Click);
            // 
            // dataGridViewDtcs
            // 
            this.dataGridViewDtcs.AllowUserToAddRows = false;
            this.dataGridViewDtcs.AllowUserToDeleteRows = false;
            this.dataGridViewDtcs.Anchor = ((System.Windows.Forms.AnchorStyles)((((System.Windows.Forms.AnchorStyles.Top | System.Windows.Forms.AnchorStyles.Bottom) 
            | System.Windows.Forms.AnchorStyles.Left) 
            | System.Windows.Forms.AnchorStyles.Right)));
            this.dataGridViewDtcs.ColumnHeadersHeightSizeMode = System.Windows.Forms.DataGridViewColumnHeadersHeightSizeMode.AutoSize;
            this.dataGridViewDtcs.Location = new System.Drawing.Point(10, 60);
            this.dataGridViewDtcs.Name = "dataGridViewDtcs";
            this.dataGridViewDtcs.ReadOnly = true;
            this.dataGridViewDtcs.RowTemplate.Height = 25;
            this.dataGridViewDtcs.Size = new System.Drawing.Size(770, 400);
            this.dataGridViewDtcs.TabIndex = 0;
            // 
            // tabPageActuators
            // 
            this.tabPageActuators.Controls.Add(this.listBoxActuators);
            this.tabPageActuators.Location = new System.Drawing.Point(4, 24);
            this.tabPageActuators.Name = "tabPageActuators";
            this.tabPageActuators.Padding = new System.Windows.Forms.Padding(3);
            this.tabPageActuators.Size = new System.Drawing.Size(792, 472);
            this.tabPageActuators.TabIndex = 4;
            this.tabPageActuators.Text = "Actuator Tests";
            this.tabPageActuators.UseVisualStyleBackColor = true;
            // 
            // listBoxActuators
            // 
            this.listBoxActuators.Anchor = ((System.Windows.Forms.AnchorStyles)((((System.Windows.Forms.AnchorStyles.Top | System.Windows.Forms.AnchorStyles.Bottom) 
            | System.Windows.Forms.AnchorStyles.Left) 
            | System.Windows.Forms.AnchorStyles.Right)));
            this.listBoxActuators.FormattingEnabled = true;
            this.listBoxActuators.ItemHeight = 15;
            this.listBoxActuators.Location = new System.Drawing.Point(10, 20);
            this.listBoxActuators.Name = "listBoxActuators";
            this.listBoxActuators.Size = new System.Drawing.Size(770, 439);
            this.listBoxActuators.TabIndex = 0;
            this.listBoxActuators.DoubleClick += new System.EventHandler(this.listBoxActuators_DoubleClick);
            // 
            // labelStatus
            // 
            this.labelStatus.Dock = System.Windows.Forms.DockStyle.Bottom;
            this.labelStatus.Location = new System.Drawing.Point(0, 500);
            this.labelStatus.Name = "labelStatus";
            this.labelStatus.Size = new System.Drawing.Size(800, 20);
            this.labelStatus.TabIndex = 1;
            this.labelStatus.Text = "Ready";
            // 
            // MainForm
            // 
            this.AutoScaleDimensions = new System.Drawing.SizeF(7F, 15F);
            this.AutoScaleMode = System.Windows.Forms.AutoScaleMode.Font;
            this.ClientSize = new System.Drawing.Size(800, 520);
            this.Controls.Add(this.tabControlMain);
            this.Controls.Add(this.labelStatus);
            this.Name = "MainForm";
            this.Text = "DiagBox Clone";
            this.tabControlMain.ResumeLayout(false);
            this.tabPageVehicle.ResumeLayout(false);
            this.groupBoxVehicle.ResumeLayout(false);
            this.groupBoxVehicle.PerformLayout();
            this.tabPageConnection.ResumeLayout(false);
            this.groupBoxConnection.ResumeLayout(false);
            this.groupBoxConnection.PerformLayout();
            this.tabPageLiveData.ResumeLayout(false);
            ((System.ComponentModel.ISupportInitialize)(this.dataGridViewPids)).EndInit();
            this.tabPageDtcs.ResumeLayout(false);
            ((System.ComponentModel.ISupportInitialize)(this.dataGridViewDtcs)).EndInit();
            this.tabPageActuators.ResumeLayout(false);
            this.ResumeLayout(false);

        }

        #endregion

        private TabControl tabControlMain;
        private TabPage tabPageVehicle;
        private TabPage tabPageConnection;
        private TabPage tabPageLiveData;
        private TabPage tabPageDtcs;
        private TabPage tabPageActuators;
        private GroupBox groupBoxVehicle;
        private ComboBox comboBoxYear;
        private Label label3;
        private ComboBox comboBoxModel;
        private Label label2;
        private ComboBox comboBoxMake;
        private Label label1;
        private GroupBox groupBoxConnection;
        private Button buttonConnect;
        private ComboBox comboBoxComPort;
        private Label label4;
        private Button buttonStopLiveData;
        private Button buttonStartLiveData;
        private DataGridView dataGridViewPids;
        private Button buttonClearDtcs;
        private Button buttonReadDtcs;
        private DataGridView dataGridViewDtcs;
        private ListBox listBoxActuators;
        private Label labelStatus;
    }
}