param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]] $Tasks
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$env:JAVA_HOME = Join-Path $root '.toolchain\jdk-21'
$env:ANDROID_HOME = Join-Path $root '.android-sdk'
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$env:ANDROID_USER_HOME = Join-Path $root '.android-home'
$env:GRADLE_USER_HOME = Join-Path $root '.gradle-home'
$env:PYTHONPATH = Join-Path $root '.pylibs'

# Room's KSP verifier and Robolectric both need a writable temp directory. The
# default Windows temp is ACL-restricted in this sandbox, so route Java temp files
# into the workspace for every Gradle/worker JVM.
$tmp = Join-Path $root '.gradle-tmp'
New-Item -ItemType Directory -Force -Path $tmp | Out-Null
$tmpForJava = $tmp.Replace('\', '/')
$env:JAVA_TOOL_OPTIONS = "-Djava.io.tmpdir=$tmpForJava -Dorg.sqlite.tmpdir=$tmpForJava"

if ($Tasks.Count -eq 0) {
    $Tasks = @('help')
}

& (Join-Path $root 'gradlew.bat') --console=plain @Tasks
exit $LASTEXITCODE
