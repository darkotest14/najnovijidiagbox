param(
  [Parameter(Mandatory=$true)] [string]$AwRootPath,
  [string]$OutputPids = "app/src/main/assets/pids.json",
  [string]$OutputDtcs = "app/src/main/assets/dtcs.json"
)

Write-Host "Scanning AWRoot at $AwRootPath"
if (-not (Test-Path $AwRootPath)) { throw "AWRoot path not found: $AwRootPath" }

# Patterns to search for
$pidKeywords = @('ConsommationMinimale','ConsommationNominale','Coefficient_Volume','PID','MESURE','PARAMETRE','LECTURE')
$dtcCodeRegex = '(?i)\b([PBCUDE]\d{3,5})\b'

# Metadata regexes (heuristic)
$unitRegexes    = @('(?i)\bunit(?:e|é)?\b\s*[:=]\s*([A-Za-z0-9%/\\-°]+)','(?i)\bunite\b\s*[:=]\s*([A-Za-z0-9%/\\-°]+)','(?i)\buom\b\s*[:=]\s*([A-Za-z0-9%/\\-°]+)')
$formulaRegexes = @('(?i)\b(formule|formula|equation|calcul|calcule)\b\s*[:=]\s*([^\r\n]+)')
$scaleRegexes   = @('(?i)\b(coeff|coefficient|scale|factor|multiplicateur|rapport)\b\s*[:=]\s*([0-9\.-]+)')
$minRegexes     = @('(?i)\b(min|minimum|min\.)\b\s*[:=]\s*([0-9\.-]+)','(?i)borne\s*(minimale|min)\s*[:=]\s*([0-9\.-]+)')
$maxRegexes     = @('(?i)\b(max|maximum|max\.)\b\s*[:=]\s*([0-9\.-]+)','(?i)borne\s*(maximale|max)\s*[:=]\s*([0-9\.-]+)')

$systemRegexes  = @('(?i)\bsysteme|syst(?:e|è)me|system\b\s*[:=]\s*([A-Za-z0-9_\- ]+)')
$severityRegexes= @('(?i)\bseverity|gravite|gravité\b\s*[:=]\s*([A-Za-z0-9_\- ]+)')
$ecuRegexes     = @('(?i)\becu|calculateur\b\s*[:=]\s*([A-Za-z0-9_\- ]+)')

$pidList = @()
$dtcList = @()

Get-ChildItem -Path $AwRootPath -Recurse -File | ForEach-Object {
  $file = $_.FullName
  $ext = $_.Extension.ToLower()
  try {
    $text = Get-Content -Raw -Path $file -ErrorAction Stop
  } catch { return }
  if ([string]::IsNullOrEmpty($text)) { continue }

  # Extract XML attributes heuristically for enrichment
  $xmlMeta = @{ unit=$null; formula=$null; scale=$null; min=$null; max=$null; system=$null; severity=$null; ecu=$null }
  if ($ext -eq '.xml') {
    try { $xml = [xml]$text } catch { $xml = $null }
    if ($xml -ne $null) {
      try { $attrs = $xml.SelectNodes('//@*') } catch { $attrs = @() }
      foreach ($attr in $attrs) {
        $n = ($attr.Name).ToLower(); $v = ($attr.Value).Trim()
        if (-not [string]::IsNullOrEmpty($v)) {
          if ($xmlMeta.unit -eq $null -and ($n -match '^(unit|unite|unité|uom)$')) { $xmlMeta.unit = $v }
          elseif ($xmlMeta.formula -eq $null -and ($n -match '^(formule|formula|equation|calc|calcule)$')) { $xmlMeta.formula = $v }
          elseif ($xmlMeta.scale -eq $null -and ($n -match '^(coeff|coefficient|scale|factor|multiplicateur|rapport)$')) { $xmlMeta.scale = $v }
          elseif ($xmlMeta.min -eq $null -and ($n -match '^(min|minimum|borne_min|minimale|min\.)$')) { $xmlMeta.min = $v }
          elseif ($xmlMeta.max -eq $null -and ($n -match '^(max|maximum|borne_max|maximale|max\.)$')) { $xmlMeta.max = $v }
          elseif ($xmlMeta.system -eq $null -and ($n -match '^(system|systeme|système)$')) { $xmlMeta.system = $v }
          elseif ($xmlMeta.severity -eq $null -and ($n -match '^(severity|gravite|gravité)$')) { $xmlMeta.severity = $v }
          elseif ($xmlMeta.ecu -eq $null -and ($n -match '^(ecu|calculateur)$')) { $xmlMeta.ecu = $v }
        }
      }
    }
  }
  if ($ext -in @('.xml','.s','.txt','.csv','.ini')) {
    # DTC extraction
    $matches = [System.Text.RegularExpressions.Regex]::Matches($text, $dtcCodeRegex)
    foreach ($m in $matches) {
      $code = $m.Groups[1].Value.ToUpper()
      $dtcObj = [PSCustomObject]@{ code=$code; description="From $([System.IO.Path]::GetFileName($file))"; source=$file }
      foreach ($rx in $systemRegexes) { $mm = [Regex]::Match($text, $rx); if ($mm.Success) { $dtcObj | Add-Member -NotePropertyName system -NotePropertyValue $mm.Groups[1].Value.Trim(); break } }
      foreach ($rx in $severityRegexes){ $mm = [Regex]::Match($text, $rx); if ($mm.Success) { $dtcObj | Add-Member -NotePropertyName severity -NotePropertyValue $mm.Groups[1].Value.Trim(); break } }
      foreach ($rx in $ecuRegexes){ $mm = [Regex]::Match($text, $rx); if ($mm.Success) { $dtcObj | Add-Member -NotePropertyName ecu -NotePropertyValue $mm.Groups[1].Value.Trim(); break } }
      # Apply XML attribute-derived metadata if not already present
      if ($xmlMeta.system -and -not $dtcObj.PSObject.Properties['system'])   { $dtcObj | Add-Member -NotePropertyName system   -NotePropertyValue $xmlMeta.system }
      if ($xmlMeta.severity -and -not $dtcObj.PSObject.Properties['severity']) { $dtcObj | Add-Member -NotePropertyName severity -NotePropertyValue $xmlMeta.severity }
      if ($xmlMeta.ecu -and -not $dtcObj.PSObject.Properties['ecu'])         { $dtcObj | Add-Member -NotePropertyName ecu      -NotePropertyValue $xmlMeta.ecu }
      $dtcList += $dtcObj
    }

    # PID-like names by keyword
    foreach ($kw in $pidKeywords) {
      $pidMatches = [Regex]::Matches($text, "(?i)\b$kw\b")
      foreach ($pm in $pidMatches) {
        $id = (Get-Random -Minimum 100 -Maximum 9999).ToString("0000")
        $pidObj = [PSCustomObject]@{ id=$id; name=$pm.Value; source="${file}:$($pm.Value)" }
        foreach ($rx in $unitRegexes)    { $mm = [Regex]::Match($text, $rx); if ($mm.Success) { $pidObj | Add-Member -NotePropertyName unit -NotePropertyValue $mm.Groups[1].Value.Trim(); break } }
        foreach ($rx in $formulaRegexes) { $mm = [Regex]::Match($text, $rx); if ($mm.Success) { $pidObj | Add-Member -NotePropertyName formula -NotePropertyValue $mm.Groups[2].Value.Trim(); break } }
        foreach ($rx in $scaleRegexes)   { $mm = [Regex]::Match($text, $rx); if ($mm.Success) { $pidObj | Add-Member -NotePropertyName scale -NotePropertyValue $mm.Groups[2].Value.Trim(); break } }
        foreach ($rx in $minRegexes)     { $mm = [Regex]::Match($text, $rx); if ($mm.Success) { $pidObj | Add-Member -NotePropertyName min -NotePropertyValue $mm.Groups[2].Value.Trim(); break } }
        foreach ($rx in $maxRegexes)     { $mm = [Regex]::Match($text, $rx); if ($mm.Success) { $pidObj | Add-Member -NotePropertyName max -NotePropertyValue $mm.Groups[2].Value.Trim(); break } }
        # Apply XML attribute-derived metadata if not already present
        if ($xmlMeta.unit -and -not $pidObj.PSObject.Properties['unit'])     { $pidObj | Add-Member -NotePropertyName unit    -NotePropertyValue $xmlMeta.unit }
        if ($xmlMeta.formula -and -not $pidObj.PSObject.Properties['formula']) { $pidObj | Add-Member -NotePropertyName formula -NotePropertyValue $xmlMeta.formula }
        if ($xmlMeta.scale -and -not $pidObj.PSObject.Properties['scale'])   { $pidObj | Add-Member -NotePropertyName scale   -NotePropertyValue $xmlMeta.scale }
        if ($xmlMeta.min -and -not $pidObj.PSObject.Properties['min'])       { $pidObj | Add-Member -NotePropertyName min     -NotePropertyValue $xmlMeta.min }
        if ($xmlMeta.max -and -not $pidObj.PSObject.Properties['max'])       { $pidObj | Add-Member -NotePropertyName max     -NotePropertyValue $xmlMeta.max }
        $pidList += $pidObj
      }
    }
  }
}

# Deduplicate DTCs by code
$dtcList = $dtcList | Group-Object code | ForEach-Object { $_.Group[0] }
# Deduplicate PIDs by name
$pidList = $pidList | Group-Object name | ForEach-Object { $_.Group[0] }

# Ensure output directories
$pidOutDir = Split-Path -Parent $OutputPids
$dtcOutDir = Split-Path -Parent $OutputDtcs
New-Item -ItemType Directory -Force -Path $pidOutDir | Out-Null
New-Item -ItemType Directory -Force -Path $dtcOutDir | Out-Null

# Serialize to JSON
$pidJson = $pidList | ConvertTo-Json -Depth 6
$dtcJson = $dtcList | ConvertTo-Json -Depth 6

Set-Content -Path $OutputPids -Value $pidJson -Encoding UTF8
Set-Content -Path $OutputDtcs -Value $dtcJson -Encoding UTF8

Write-Host "Generated PIDs: $($pidList.Count) -> $OutputPids"
Write-Host "Generated DTCs: $($dtcList.Count) -> $OutputDtcs"



