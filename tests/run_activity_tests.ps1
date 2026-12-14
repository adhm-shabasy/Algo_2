# Runs activity_<ID>.jar on every tests\activity\*.in file and compares the
# result with the matching .expected file.
#
# Usage (from the project folder):
#   powershell -ExecutionPolicy Bypass -File tests\run_activity_tests.ps1
#   powershell -ExecutionPolicy Bypass -File tests\run_activity_tests.ps1 -Big   # also a 1,000,000-activity timing test

param(
    [string]$Id = "23010270",
    [switch]$Big
)

$root    = Split-Path -Parent $PSScriptRoot
$jar     = Join-Path $root "activity_$Id.jar"
$testDir = Join-Path $PSScriptRoot "activity"

if (-not (Test-Path $jar)) { Write-Host "Jar not found: $jar" -ForegroundColor Red; exit 1 }

$pass = 0; $fail = 0
foreach ($in in Get-ChildItem $testDir -Filter *.in | Sort-Object Name) {
    $base     = [IO.Path]::GetFileNameWithoutExtension($in.Name)
    $expected = (Get-Content (Join-Path $testDir "$base.expected") -Raw).Trim()
    $outFile  = Join-Path $testDir "${base}_$Id.out"
    if (Test-Path $outFile) { Remove-Item $outFile }

    & java -jar $jar $in.FullName | Out-Null      # absolute path, as the TA will run it

    if (-not (Test-Path $outFile)) {
        Write-Host ("FAIL  {0,-32} no output file {1}" -f $base, (Split-Path -Leaf $outFile)) -ForegroundColor Red
        $fail++; continue
    }
    $actual = (Get-Content $outFile -Raw).Trim()
    if ($actual -eq $expected) {
        Write-Host ("PASS  {0,-32} {1}" -f $base, $actual) -ForegroundColor Green; $pass++
    } else {
        Write-Host ("FAIL  {0,-32} expected {1}, got {2}" -f $base, $expected, $actual) -ForegroundColor Red; $fail++
    }
}
Write-Host ""
Write-Host "$pass passed, $fail failed"

if ($Big) {
    $bigFile = Join-Path $env:TEMP "activity_big.in"
    Write-Host "`nGenerating 1,000,000 random activities in $bigFile ..."
    $rng = New-Object System.Random 1
    $sb  = New-Object System.Text.StringBuilder
    [void]$sb.AppendLine("1000000")
    for ($i = 0; $i -lt 1000000; $i++) {
        $s = $rng.Next(0, 1000000000)
        [void]$sb.AppendLine("$s $($s + 1 + $rng.Next(0, 1000000)) $(1 + $rng.Next(0, 1000000))")
    }
    [IO.File]::WriteAllText($bigFile, $sb.ToString())
    $t = Measure-Command { & java -jar $jar $bigFile | Out-Host }
    Write-Host ("Took {0:N2} s" -f $t.TotalSeconds)
}

if ($fail -gt 0) { exit 1 }
