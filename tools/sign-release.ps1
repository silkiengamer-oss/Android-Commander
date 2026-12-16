[CmdletBinding()]
param(
    [string]$CandidateDir = $PSScriptRoot,
    [string]$SdkRoot,
    [string]$Keystore,
    [string]$KeyAlias,
    [switch]$VerifyOnly
)
$ErrorActionPreference = 'Stop'
# Public certificate observed on the published 0.8 beta and the compatible local 0.9.5 beta.
$ExpectedSigner = '7aa5716d4755649585909d728c491c4dc448cb55d39fea33877f018670711b67'
$ExpectedPackage = 'app.androidcommander.local'
$CandidateDir = (Resolve-Path -LiteralPath $CandidateDir).Path
$receipt = Get-Content -LiteralPath (Join-Path $CandidateDir 'CANDIDATE.json') -Raw | ConvertFrom-Json
if ($receipt.schema -ne 1 -or $receipt.status -cne 'UNSIGNED' -or $receipt.package -cne $ExpectedPackage -or
    $receipt.expectedSignerSha256 -cne $ExpectedSigner -or
    $receipt.versionName -cnotmatch '^[0-9]{1,6}(\.[0-9]{1,6}){1,3}(-beta)?$' -or
    [string]$receipt.versionCode -notmatch '^[1-9][0-9]{0,9}$' -or [int64]$receipt.versionCode -gt 2147483647 -or
    $receipt.sourceCommit -cnotmatch '^[0-9a-f]{40}$' -or $receipt.sha256 -cnotmatch '^[0-9a-f]{64}$') {
    throw 'El recibo del candidato no es valido.'
}
$expectedName = "Android-Commander-$($receipt.versionName)-UNSIGNED.apk"
if ($receipt.unsignedFile -cne $expectedName) { throw 'El nombre de la APK no coincide con el recibo.' }
$apk = Join-Path $CandidateDir $expectedName
if (-not (Test-Path -LiteralPath $apk -PathType Leaf)) { throw 'Falta la APK sin firmar.' }
$len = (Get-Item -LiteralPath $apk).Length
if ($len -ne $receipt.size -or $len -le 0 -or $len -gt 30MB) { throw 'El tamano de la APK no coincide.' }
if ((Get-FileHash -LiteralPath $apk -Algorithm SHA256).Hash.ToLowerInvariant() -cne $receipt.sha256) {
    throw 'SHA-256 del candidato incorrecto. No se firmara.'
}
if ((Get-Content -LiteralPath (Join-Path $CandidateDir 'SOURCE-COMMIT.txt') -Raw).Trim() -cne $receipt.sourceCommit) {
    throw 'El commit del candidato no coincide.'
}
$sumLine = "$($receipt.sha256)  $expectedName"
if ((Get-Content -LiteralPath (Join-Path $CandidateDir 'SHA256SUMS.txt') -Raw).Trim() -cne $sumLine) {
    throw 'El checksum del candidato no coincide.'
}

if ([string]::IsNullOrWhiteSpace($SdkRoot)) {
    $choices = @($env:ANDROID_HOME, $env:ANDROID_SDK_ROOT, (Join-Path $env:LOCALAPPDATA 'AndroidCommanderBuild\sdk'), (Join-Path $env:LOCALAPPDATA 'Android\Sdk'))
    foreach ($candidate in $choices) {
        if ($candidate -and (Test-Path -LiteralPath (Join-Path $candidate 'build-tools\35.0.0\apksigner.bat'))) {
            $SdkRoot = $candidate
            break
        }
    }
}
if (-not $SdkRoot) { throw 'No se encontraron Android Build Tools 35.0.0. Indica -SdkRoot.' }
$buildTools = Join-Path $SdkRoot 'build-tools\35.0.0'
$signer = Join-Path $buildTools 'apksigner.bat'
$aapt = Join-Path $buildTools 'aapt2.exe'
$aligner = Join-Path $buildTools 'zipalign.exe'
foreach ($tool in @($signer,$aapt,$aligner)) {
    if (-not (Test-Path -LiteralPath $tool -PathType Leaf)) { throw "Falta la herramienta $tool" }
}
# This sets JAVA_HOME for the current process only; no system configuration is changed.
if (-not $env:JAVA_HOME -or -not (Test-Path -LiteralPath (Join-Path $env:JAVA_HOME 'bin\java.exe'))) {
    $jbr = 'C:\Program Files\Android\Android Studio\jbr'
    if (Test-Path -LiteralPath (Join-Path $jbr 'bin\java.exe')) { $env:JAVA_HOME = $jbr }
}

function Assert-Badging([string]$Path) {
    $badging = @(& $aapt dump badging $Path)
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo leer el manifiesto de la APK.' }
    $line = $badging | Where-Object { $_ -match '^package:' } | Select-Object -First 1
    $expected = "package: name='$ExpectedPackage' versionCode='$($receipt.versionCode)' versionName='$($receipt.versionName)'"
    if (-not $line -or -not $line.StartsWith($expected, [StringComparison]::Ordinal)) {
        throw 'El paquete, versionName o versionCode real no coincide.'
    }
}

& $signer version
if ($LASTEXITCODE -ne 0) { throw 'apksigner no esta operativo.' }
Assert-Badging $apk
& $aligner -c 4 $apk
if ($LASTEXITCODE -ne 0) { throw 'La APK no esta alineada.' }
# The unsigned artifact is expected to fail signature verification.
$previousPreference = $ErrorActionPreference
try {
    $ErrorActionPreference = 'Continue'
    & $signer verify $apk *> $null
    $unsignedCode = $LASTEXITCODE
} finally {
    $ErrorActionPreference = $previousPreference
}
if ($unsignedCode -eq 0) { throw 'La entrada ya esta firmada. Usa exclusivamente la APK UNSIGNED.' }
Write-Host "Candidato comprobado: $($receipt.versionName) (versionCode $($receipt.versionCode))"
Write-Host "Commit: $($receipt.sourceCommit)"
Write-Host "SHA-256: $($receipt.sha256)"
if ($VerifyOnly) { Write-Host 'CANDIDATE_VERIFIED'; return }

Write-Host ''
Write-Host 'Se usara el certificado original de distribucion. No compartas la contrasena.'
Write-Host 'apksigner te pedira la contrasena directamente en esta ventana.'
if ([string]::IsNullOrWhiteSpace($Keystore)) {
    try {
        Add-Type -AssemblyName System.Windows.Forms
        $picker = New-Object System.Windows.Forms.OpenFileDialog
        $picker.Title = 'Selecciona el almacen de claves ORIGINAL de Android Commander'
        $picker.Filter = 'Almacenes de claves (*.jks;*.keystore;*.p12)|*.jks;*.keystore;*.p12|Todos los archivos (*.*)|*.*'
        $picker.InitialDirectory = Join-Path $env:LOCALAPPDATA 'AndroidCommanderBuild'
        try {
            if ($picker.ShowDialog() -eq [System.Windows.Forms.DialogResult]::OK) { $Keystore = $picker.FileName }
        } finally { $picker.Dispose() }
    } catch {
        Write-Host 'No se pudo abrir el selector de archivos.'
        $Keystore = (Read-Host 'Ruta del almacen de claves original (.jks/.keystore/.p12)').Trim().Trim('"')
    }
}
if (-not $Keystore -or -not (Test-Path -LiteralPath $Keystore -PathType Leaf)) { throw 'No se encontro el almacen de claves.' }
if ([string]::IsNullOrWhiteSpace($KeyAlias)) {
    $KeyAlias = (Read-Host 'Alias de la clave (Intro si solo contiene una clave)').Trim()
}

$signedName = "Android-Commander-$($receipt.versionName).apk"
$outDir = Join-Path $CandidateDir 'signed'
if (Test-Path -LiteralPath $outDir) { throw 'Ya existe la carpeta signed. No se sobrescribira; conserva o mueve el resultado anterior.' }
$work = Join-Path $CandidateDir ('.signing-' + [Guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $work | Out-Null
$outApk = Join-Path $work $signedName
try {
    $arguments = @('sign','--ks',$Keystore)
    if ($KeyAlias) { $arguments += @('--ks-key-alias',$KeyAlias) }
    $arguments += @('--out',$outApk,$apk)
    # No password flags, credential files, environment secrets or output capture.
    & $signer @arguments
    if ($LASTEXITCODE -ne 0) { throw 'La firma no se completo.' }
    $certOutput = @(& $signer verify --verbose --print-certs $outApk)
    if ($LASTEXITCODE -ne 0) { throw 'La APK firmada no supera apksigner verify.' }
    $certs = @($certOutput | ForEach-Object {
        if ($_ -match '^Signer #[0-9]+ certificate SHA-256 digest: ([0-9a-fA-F]{64})$') { $Matches[1].ToLowerInvariant() }
    })
    if ($certs.Count -ne 1 -or $certs[0] -cne $ExpectedSigner) {
        throw 'Certificado distinto al original. No se generara una APK de actualizacion.'
    }
    Assert-Badging $outApk
    & $aligner -c 4 $outApk
    if ($LASTEXITCODE -ne 0) { throw 'La APK firmada no esta alineada.' }
    $signedHash = (Get-FileHash -LiteralPath $outApk -Algorithm SHA256).Hash.ToLowerInvariant()
    $signedSize = (Get-Item -LiteralPath $outApk).Length
    if ($signedSize -le 0 -or $signedSize -gt 30MB) { throw 'La APK firmada supera el limite de distribucion.' }
    $finalReceipt = [ordered]@{
        schema=1; package=$ExpectedPackage; versionName=$receipt.versionName; versionCode=$receipt.versionCode;
        sourceCommit=$receipt.sourceCommit; file=$signedName; sha256=$signedHash; size=$signedSize;
        signerSha256=$ExpectedSigner; unsignedSha256=$receipt.sha256; status='SIGNED_VERIFIED'
    }
    $utf8 = [System.Text.UTF8Encoding]::new($false)
    [IO.File]::WriteAllText((Join-Path $work 'RELEASE-RECEIPT.json'), (($finalReceipt | ConvertTo-Json) + "`n"), $utf8)
    [IO.File]::WriteAllText((Join-Path $work 'SHA256SUMS.txt'), "$signedHash  $signedName`n", [Text.Encoding]::ASCII)
    [IO.File]::WriteAllText((Join-Path $work 'SOURCE-COMMIT.txt'), "$($receipt.sourceCommit)`n", [Text.Encoding]::ASCII)
    [IO.File]::WriteAllText((Join-Path $work 'SIGNER-SHA256.txt'), "$ExpectedSigner`n", [Text.Encoding]::ASCII)
    if (Test-Path -LiteralPath $outDir) { throw 'La carpeta signed ya existe.' }
    [IO.Directory]::Move($work, $outDir)
    Write-Host "APK firmada y verificada: $(Join-Path $outDir $signedName)" -ForegroundColor Green
    Write-Host 'No se ha publicado ni instalado automaticamente.'
} finally {
    if (Test-Path -LiteralPath $work) { Remove-Item -LiteralPath $work -Recurse -Force }
}
