# Runs the report experiments: huffman_<ID>.jar for n = 1..5 on each file
# (compress, decompress, SHA-256 check), then 7-zip, and saves everything to
# results.csv in the experiments folder.
#
# Usage (from the project folder):
#   powershell -ExecutionPolicy Bypass -File tests\run_experiments.ps1

param(
    [string]$Id = "23010270",
    [string]$ExpDir = (Join-Path (Split-Path -Parent (Split-Path -Parent $PSScriptRoot)) "experiments"),
    [string]$SevenZip = "F:\7-Zip\7z.exe",
    [int[]]$Ns = @(1, 2, 3, 4, 5),
    [string[]]$Files = @("gbbct10_old.seq", "Algorithms - Lectures 7 (Greedy algorithms).pdf")
)

$root = Split-Path -Parent $PSScriptRoot
$jar  = Join-Path $root "huffman_$Id.jar"
$csv  = Join-Path $ExpDir "results.csv"
$rows = @()

function Get-Seconds($text, $label) {
    if ($text -match "$label time: ([0-9.,]+) s") { return [double]($Matches[1] -replace ',', '.') }
    return $null
}

foreach ($name in $Files) {
    $f = Join-Path $ExpDir $name
    if (-not (Test-Path $f)) { Write-Host "Missing: $f" -ForegroundColor Red; continue }
    $orig = (Get-Item $f).Length
    $origHash = (Get-FileHash $f -Algorithm SHA256).Hash
    Write-Host "`n=== $name ($orig bytes)" -ForegroundColor Cyan

    foreach ($n in $Ns) {
        $hc  = Join-Path $ExpDir "$Id.$n.$name.hc"
        $ext = Join-Path $ExpDir "extracted.$Id.$n.$name"
        Remove-Item -LiteralPath $hc, $ext -ErrorAction SilentlyContinue

        $cOut = (& java -jar $jar c $f $n) -join "`n"
        $dOut = (& java -jar $jar d $hc) -join "`n"
        $ok   = (Get-FileHash -LiteralPath $ext -Algorithm SHA256).Hash -eq $origHash
        $comp = (Get-Item -LiteralPath $hc).Length
        Remove-Item -LiteralPath $ext

        $row = [pscustomobject]@{
            File = $name; Method = "Huffman n=$n"; OriginalBytes = $orig; CompressedBytes = $comp
            Ratio = [math]::Round($comp / $orig, 4)
            CompressSec = Get-Seconds $cOut "Compression"; DecompressSec = Get-Seconds $dOut "Decompression"
            RoundTripSHA256 = if ($ok) { "OK" } else { "MISMATCH" }
        }
        $rows += $row
        $row | Format-Table -HideTableHeaders | Out-String | ForEach-Object { Write-Host $_.Trim() }
    }

    foreach ($lvl in @(5, 9)) {
        $sz = Join-Path $ExpDir "$name.mx$lvl.7z"
        Remove-Item -LiteralPath $sz -ErrorAction SilentlyContinue
        $t = Measure-Command { & $SevenZip a -t7z "-mx=$lvl" $sz $f | Out-Null }
        $comp = (Get-Item -LiteralPath $sz).Length
        $label = if ($lvl -eq 5) { "7-zip (7z, default -mx=5)" } else { "7-zip (7z, ultra -mx=9)" }
        $row = [pscustomobject]@{
            File = $name; Method = $label; OriginalBytes = $orig; CompressedBytes = $comp
            Ratio = [math]::Round($comp / $orig, 4); CompressSec = [math]::Round($t.TotalSeconds, 3)
            DecompressSec = $null; RoundTripSHA256 = "-"
        }
        $rows += $row
        $row | Format-Table -HideTableHeaders | Out-String | ForEach-Object { Write-Host $_.Trim() }
    }
}

$rows | Export-Csv -NoTypeInformation -Path $csv
Write-Host "`nSaved $csv"
$rows | Format-Table File, Method, CompressedBytes, Ratio, CompressSec, DecompressSec, RoundTripSHA256 -AutoSize
