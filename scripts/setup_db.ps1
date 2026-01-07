# Database Setup Script for OEBP
$server = "localhost"
$mysqlUser = "root"
$mysqlPass = "@paraspatil7777777" 

Write-Host "------------------------------------------------------" -ForegroundColor Cyan
Write-Host "  Setting up Online Bill Payment Database..." -ForegroundColor Cyan
Write-Host "------------------------------------------------------" -ForegroundColor Cyan

# Execute SQL script using the provided password
& mysql -u $mysqlUser -p$mysqlPass -e "source database/schema.sql"

if ($LASTEXITCODE -eq 0) {
    Write-Host "SUCCESS: Database and Admin Users setup successfully!" -ForegroundColor Green
}
else {
    Write-Host "ERROR: Database setup failed. Please ensure MySQL is running and your password is correct." -ForegroundColor Red
}

Write-Host "Press any key to exit..."
$x = $host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
