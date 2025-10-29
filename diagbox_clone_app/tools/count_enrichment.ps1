param(
  [string]$PidPath = "app/src/main/assets/pids.json",
  [string]$DtcPath = "app/src/main/assets/dtcs.json"
)

$pidData = @()
$dtcData = @()
if (Test-Path $PidPath) {
  try { $pidData = Get-Content -Raw -Path $PidPath | ConvertFrom-Json } catch { $pidData = @() }
}
if (Test-Path $DtcPath) {
  try { $dtcData = Get-Content -Raw -Path $DtcPath | ConvertFrom-Json } catch { $dtcData = @() }
}

function CountProp($data, $prop) {
  if ($null -eq $data) { return 0 }
  return ($data | Where-Object { $_.PSObject.Properties.Name -contains $prop } | Measure-Object).Count
}

$results = [ordered]@{
  pid_unit     = CountProp $pidData 'unit'
  pid_formula  = CountProp $pidData 'formula'
  pid_scale    = CountProp $pidData 'scale'
  pid_min      = CountProp $pidData 'min'
  pid_max      = CountProp $pidData 'max'
  dtc_system   = CountProp $dtcData 'system'
  dtc_severity = CountProp $dtcData 'severity'
}

$results | ConvertTo-Json -Compress
