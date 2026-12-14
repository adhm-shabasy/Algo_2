# Round-trip tests for huffman_<ID>.jar: compress, decompress, and check the
# extracted file is byte-for-byte identical to the original.
#
# Usage (from the project folder):
#   powershell -ExecutionPolicy Bypass -File tests\run_huffman_tests.ps1
#   powershell -ExecutionPolicy Bypass -File tests\run_huffman_tests.ps1 -File C:\abs\path\to\any.file   # your own file

param(
    [string]$Id = "23010270",
    [string]$File = "",
    [string]$Ns = "1,2,3,4,5,7,16"
)
$nList = @($Ns -split '[,\s]+' | Where-Object { $_ -ne "" } | ForEach-Object { [int]$_ })

$root    = Split-Path -Parent $PSScriptRoot
$jar     = Join-Path $root "huffman_$Id.jar"
$testDir = Join-Path $PSScriptRoot "huffman"
if (-not (Test-Path $jar)) { Write-Host "Jar not found: $jar" -ForegroundColor Red; exit 1 }
New-Item -ItemType Directory -Force $testDir | Out-Null

function New-TestFile($name, [byte[]]$bytes) {
    $p = Join-Path $testDir $name
    [IO.File]::WriteAllBytes($p, $bytes)
    return $p
}

# ---- test inputs ----------------------------------------------------------
$files = @()
if ($File -ne "") {
    $files += (Resolve-Path $File).Path
} else {
    $rng = New-Object System.Random 7
    $enc = [Text.Encoding]::ASCII

    $files += New-TestFile "empty.bin"       ([byte[]]@())
    $files += New-TestFile "one_byte.bin"    ([byte[]]@(65))
    $files += New-TestFile "same_byte.bin"   ([byte[]](,0x41 * 1000))                  # only 1 distinct symbol
    $files += New-TestFile "two_symbols.txt" ($enc.GetBytes("ab" * 500 + "a"))
    $files += New-TestFile "sheet_q6.txt"    ($enc.GetBytes(
        ("a" * 110) + ("b" * 30) + ("c" * 35) + ("d" * 45) + ("e" * 250) + ("f" * 90) + ("g" * 20) + ("h" * 50)))
    $files += New-TestFile "short_tail.txt"  ($enc.GetBytes("hello world!!"))           # 13 bytes: tail for most n

    $all = New-Object byte[] 256; for ($i = 0; $i -lt 256; $i++) { $all[$i] = [byte]$i }
    $files += New-TestFile "all_256_bytes.bin" $all

    $rand = New-Object byte[] 200000; $rng.NextBytes($rand)
    $files += New-TestFile "random.bin" $rand                                           # incompressible

    $dna = New-Object byte[] 300001; $acgt = $enc.GetBytes("ACGT")
    for ($i = 0; $i -lt $dna.Length; $i++) { $dna[$i] = $acgt[$rng.Next(4)] }
    $files += New-TestFile "dna_like.txt" $dna                                          # like the genome file

    # The project's own source code as a realistic text file
    $src = (Get-ChildItem (Join-Path $root "huffman\src") -Filter *.java | ForEach-Object { Get-Content $_.FullName -Raw }) -join "`n"
    $files += New-TestFile "java_sources.txt" ($enc.GetBytes($src))
}

# ---- run ------------------------------------------------------------------
$pass = 0; $fail = 0
foreach ($f in $files) {
    $dir  = Split-Path -Parent $f
    $name = Split-Path -Leaf $f
    $orig = (Get-Item $f).Length
    foreach ($n in $nList) {
        $hc  = Join-Path $dir "$Id.$n.$name.hc"
        $ext = Join-Path $dir "extracted.$Id.$n.$name"
        Remove-Item $hc, $ext -ErrorAction SilentlyContinue

        & java -jar $jar c $f $n | Out-Null
        if ($LASTEXITCODE -ne 0 -or -not (Test-Path $hc)) {
            Write-Host ("FAIL  {0,-20} n={1,-3} compression failed" -f $name, $n) -ForegroundColor Red; $fail++; continue
        }
        & java -jar $jar d $hc | Out-Null
        if ($LASTEXITCODE -ne 0 -or -not (Test-Path $ext)) {
            Write-Host ("FAIL  {0,-20} n={1,-3} decompression failed" -f $name, $n) -ForegroundColor Red; $fail++; continue
        }

        $same = (Get-FileHash $f).Hash -eq (Get-FileHash $ext).Hash
        $comp = (Get-Item $hc).Length
        $ratio = if ($orig -gt 0) { "{0:P1}" -f ($comp / $orig) } else { "-" }
        if ($same) {
            Write-Host ("PASS  {0,-20} n={1,-3} {2,9} -> {3,9} bytes  ratio {4}" -f $name, $n, $orig, $comp, $ratio) -ForegroundColor Green; $pass++
        } else {
            Write-Host ("FAIL  {0,-20} n={1,-3} extracted file differs from original" -f $name, $n) -ForegroundColor Red; $fail++
        }
        if ($File -eq "") { Remove-Item $hc, $ext }
    }
}
Write-Host ""
Write-Host "$pass passed, $fail failed"
if ($fail -gt 0) { exit 1 }
