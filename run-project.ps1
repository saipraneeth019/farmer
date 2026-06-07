$root = Split-Path -Parent $MyInvocation.MyCommand.Definition

Write-Host "Starting Crop Deal backend services from $root"

Start-Process -FilePath "$root\apache-maven-3.9.9\bin\mvn.cmd" -ArgumentList '-pl config-server spring-boot:run' -WorkingDirectory $root
Write-Host "Waiting for config server to become available..."
$ready = $false
for ($i = 0; $i -lt 20; $i++) {
    Start-Sleep -Seconds 2
    try {
        $resp = Invoke-WebRequest -Uri 'http://localhost:8888/actuator/health' -UseBasicParsing -TimeoutSec 5
        if ($resp.StatusCode -eq 200) { $ready = $true; break }
    } catch { }
}
if (-not $ready) {
    Write-Host "Warning: config server did not become available within 40 seconds. Continuing startup anyway."
}
Start-Process -FilePath "$root\apache-maven-3.9.9\bin\mvn.cmd" -ArgumentList '-pl eureka-server spring-boot:run' -WorkingDirectory $root
Start-Process -FilePath "$root\apache-maven-3.9.9\bin\mvn.cmd" -ArgumentList '-pl auth-service spring-boot:run' -WorkingDirectory $root
Start-Process -FilePath "$root\apache-maven-3.9.9\bin\mvn.cmd" -ArgumentList '-pl api-gateway spring-boot:run' -WorkingDirectory $root
Start-Process -FilePath "$root\apache-maven-3.9.9\bin\mvn.cmd" -ArgumentList '-pl farmer-service spring-boot:run' -WorkingDirectory $root
Start-Process -FilePath "$root\apache-maven-3.9.9\bin\mvn.cmd" -ArgumentList '-pl dealer-service spring-boot:run' -WorkingDirectory $root
Start-Process -FilePath "$root\apache-maven-3.9.9\bin\mvn.cmd" -ArgumentList '-pl transaction-service spring-boot:run' -WorkingDirectory $root

Write-Host "Services launched. Config server at http://localhost:8888"
Write-Host "Eureka at http://localhost:8761"
Write-Host "Auth service at http://localhost:8085/api/auth"
Write-Host "API gateway at http://localhost:8080"
Write-Host "Farmer service at http://localhost:8081/api/farmers"
Write-Host "Dealer service at http://localhost:8082/api/dealers"
Write-Host "Transaction service at http://localhost:8083/api/payments"
Write-Host "Angular frontend: start in cropdeal-ui with npm start and open http://localhost:4200"
Write-Host "Angular frontend is located in cropdeal-ui. Run npm install and npm start inside that folder to open http://localhost:4200"
