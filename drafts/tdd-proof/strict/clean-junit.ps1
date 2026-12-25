# Display filter: keep only per-test JUnit lines and the four test counters.
foreach ($line in $input) {
    if ($line -match 'tests (found|started|successful|failed)') {
        Write-Output $line.Trim([char[]]'[] ')
        continue
    }
    if ($line -notmatch '\[(OK|X)\]') { continue }
    $idx = $line.IndexOf('-- ')
    if ($idx -lt 0) { continue }
    $name = $line.Substring($idx + 3)
    if ($name -match '^(JUnit Platform Suite|JUnit Jupiter|JUnit Vintage|WhiteTests|State_testing|CreditScoreServiceTest) \[OK\]$') { continue }
    Write-Output $name
}
