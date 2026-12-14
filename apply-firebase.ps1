$ErrorActionPreference = "Stop"

# 1. Top-level build file: declare the google-services plugin
$root = ".\build.gradle.kts"
$t = Get-Content $root -Raw
if ($t -notmatch "google-services") {
    $t = $t -replace 'alias\(libs\.plugins\.compose\.compiler\) apply false', ('alias(libs.plugins.compose.compiler) apply false' + "`n" + '    id("com.google.gms.google-services") version "4.5.0" apply false')
    Set-Content $root $t
    Write-Host "Updated build.gradle.kts"
}

# 2. App build file: apply the plugin and add the Firebase libraries
$app = ".\app\build.gradle.kts"
$t = Get-Content $app -Raw
if ($t -notmatch "google-services") {
    $t = $t -replace 'alias\(libs\.plugins\.compose\.compiler\)', ('alias(libs.plugins.compose.compiler)' + "`n" + '    id("com.google.gms.google-services")')
}
if ($t -notmatch "firebase-bom") {
    $deps = @(
        '    implementation(platform("com.google.firebase:firebase-bom:34.17.0"))',
        '    implementation("com.google.firebase:firebase-auth")',
        '    implementation("com.google.firebase:firebase-firestore")',
        '    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")'
    ) -join "`n"
    $t = $t -replace '(implementation\("androidx\.navigation:navigation-compose:2\.8\.5"\))', ('$1' + "`n" + $deps)
}
Set-Content $app $t
Write-Host "Updated app\build.gradle.kts"

# 3. Manifest: internet permission
$m = ".\app\src\main\AndroidManifest.xml"
$x = Get-Content $m -Raw
if ($x -notmatch "android.permission.INTERNET") {
    $x = $x -replace '<application', ('<uses-permission android:name="android.permission.INTERNET" />' + "`n`n    <application")
    Set-Content $m $x
    Write-Host "Updated AndroidManifest.xml"
}

# 4. Keep the Firebase config file out of Git
if (-not (Select-String -Path .\.gitignore -Pattern "google-services.json" -Quiet)) {
    Add-Content .\.gitignore "`napp/google-services.json"
    Write-Host "Added google-services.json to .gitignore"
}

Write-Host ""
Write-Host "Done. Checking results:"
Select-String -Path $root, $app -Pattern "google-services|firebase|play-services"
