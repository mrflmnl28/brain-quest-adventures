# Compiles Brain Quest Adventures (no Python required) and runs headless verification tests.
# Usage:
#   powershell -ExecutionPolicy Bypass -File tools\verify.ps1
#   powershell -ExecutionPolicy Bypass -File tools\verify.ps1 -WithDerby
param(
    [switch]$WithDerby
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$bin = Join-Path $root 'bin'
$toolsClasses = Join-Path $root 'tools\classes'
$lib = Join-Path $root 'lib'

function Find-Tool([string]$name) {
    if ($env:JAVA_HOME) {
        $candidate = Join-Path $env:JAVA_HOME "bin\$name.exe"
        if (Test-Path $candidate) { return $candidate }
    }
    $cmd = Get-Command "$name.exe" -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    return $name
}

$javac = Find-Tool 'javac'
$java = Find-Tool 'java'

function Invoke-Step([string]$label, [scriptblock]$body) {
    Write-Host "== $label" -ForegroundColor Cyan
    & $body
    if ($LASTEXITCODE -ne 0) {
        throw "$label failed with exit code $LASTEXITCODE"
    }
}

Invoke-Step 'build (skip atlas & python validator)' {
    powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot 'build.ps1') -SkipAtlas -SkipValidate
}

New-Item -ItemType Directory -Force -Path $toolsClasses | Out-Null

$testSources = @(
    (Join-Path $PSScriptRoot 'TitleFlowTest.java'),
    (Join-Path $PSScriptRoot 'EdgeCollisionTest.java'),
    (Join-Path $PSScriptRoot 'BaselineReplayTest.java'),
    (Join-Path $PSScriptRoot 'CombatReplayTest.java'),
    (Join-Path $PSScriptRoot 'GatheringReplayTest.java'),
    (Join-Path $PSScriptRoot 'FarmingReplayTest.java'),
    (Join-Path $PSScriptRoot 'CraftingMachineReplayTest.java'),
    (Join-Path $PSScriptRoot 'FishingReplayTest.java'),
    (Join-Path $PSScriptRoot 'MiningReplayTest.java'),
    (Join-Path $PSScriptRoot 'RestorationLoopReplayTest.java'),
    (Join-Path $PSScriptRoot 'HeroRosterEquipmentTest.java'),
    (Join-Path $PSScriptRoot 'FighterCombatReplayTest.java'),
    (Join-Path $PSScriptRoot 'RangerCombatReplayTest.java'),
    (Join-Path $PSScriptRoot 'ScholarCombatReplayTest.java'),
    (Join-Path $PSScriptRoot 'WandererCombatReplayTest.java'),
    (Join-Path $PSScriptRoot 'LifeSkillAnimationsReplayTest.java'),
    (Join-Path $PSScriptRoot 'BombsRingsGuildReplayTest.java'),
    (Join-Path $PSScriptRoot 'ExpandedFarmingReplayTest.java'),
    (Join-Path $PSScriptRoot 'RanchAnimalsPetReplayTest.java'),
    (Join-Path $PSScriptRoot 'FishingGearCrabPotReplayTest.java'),
    (Join-Path $PSScriptRoot 'ProfessionsLuckStardropReplayTest.java')
)
if ($WithDerby) {
    $testSources += @(
        (Join-Path $PSScriptRoot 'CreateCheatAccount.java'),
        (Join-Path $PSScriptRoot 'CheatLoginTest.java')
    )
}

Invoke-Step 'compile verification tests' {
    & $javac -encoding UTF-8 -d $toolsClasses -cp "$bin;$root\src;$lib\*" $testSources
}

$runtimeCp = "$toolsClasses;$bin;$root\src;$root\res;$lib\*"

Invoke-Step 'TitleFlowTest' {
    & $java '-Djava.awt.headless=true' -cp $runtimeCp TitleFlowTest
}

Invoke-Step 'EdgeCollisionTest' {
    & $java '-Djava.awt.headless=true' -cp $runtimeCp EdgeCollisionTest
}

Invoke-Step 'CombatReplayTest' {
    & $java '-Djava.awt.headless=true' -cp $runtimeCp CombatReplayTest
}

Invoke-Step 'HeroRosterEquipmentTest' {
    & $java '-Djava.awt.headless=true' -cp $runtimeCp HeroRosterEquipmentTest
}

Invoke-Step 'FighterCombatReplayTest' {
    & $java '-Djava.awt.headless=true' -cp $runtimeCp FighterCombatReplayTest
}

Invoke-Step 'RangerCombatReplayTest' {
    & $java '-Djava.awt.headless=true' -cp $runtimeCp RangerCombatReplayTest
}

Invoke-Step 'ScholarCombatReplayTest' {
    & $java '-Djava.awt.headless=true' -cp $runtimeCp ScholarCombatReplayTest
}

Invoke-Step 'WandererCombatReplayTest' {
    & $java '-Djava.awt.headless=true' -cp $runtimeCp WandererCombatReplayTest
}

Invoke-Step 'LifeSkillAnimationsReplayTest' {
    & $java '-Djava.awt.headless=true' -cp $runtimeCp LifeSkillAnimationsReplayTest
}

if ($WithDerby) {
    Invoke-Step 'start Derby server' {
        powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $root '.vscode\start-derby.ps1')
    }

    $dbDir = Join-Path $root 'derby-data\Player_account'
    if (-not (Test-Path $dbDir)) {
        Invoke-Step 'initialize Derby schema' {
            $ijCp = "$lib\*"
            & $java -cp $ijCp org.apache.derby.tools.ij (Join-Path $root '.vscode\derby\schema.sql')
        }
    }

    Invoke-Step 'CreateCheatAccount (idempotent seed)' {
        & $java -cp "$toolsClasses;$lib\*" CreateCheatAccount
    }

    Invoke-Step 'CheatLoginTest' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp CheatLoginTest
    }

    Invoke-Step 'BaselineReplayTest (--derby)' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp BaselineReplayTest --derby
    }

    Invoke-Step 'GatheringReplayTest (--derby)' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp GatheringReplayTest --derby
    }

    Invoke-Step 'FarmingReplayTest (--derby)' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp FarmingReplayTest --derby
    }

    Invoke-Step 'CraftingMachineReplayTest (--derby)' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp CraftingMachineReplayTest --derby
    }

    Invoke-Step 'FishingReplayTest (--derby)' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp FishingReplayTest --derby
    }

    Invoke-Step 'MiningReplayTest (--derby)' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp MiningReplayTest --derby
    }

    Invoke-Step 'RestorationLoopReplayTest (--derby)' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp RestorationLoopReplayTest --derby
    }

    Invoke-Step 'BombsRingsGuildReplayTest (--derby)' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp BombsRingsGuildReplayTest --derby
    }

    Invoke-Step 'ExpandedFarmingReplayTest (--derby)' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp ExpandedFarmingReplayTest --derby
    }

    Invoke-Step 'RanchAnimalsPetReplayTest (--derby)' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp RanchAnimalsPetReplayTest --derby
    }

    Invoke-Step 'FishingGearCrabPotReplayTest (--derby)' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp FishingGearCrabPotReplayTest --derby
    }

    Invoke-Step 'ProfessionsLuckStardropReplayTest (--derby)' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp ProfessionsLuckStardropReplayTest --derby
    }
} else {
    Invoke-Step 'BaselineReplayTest' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp BaselineReplayTest
    }

    Invoke-Step 'GatheringReplayTest' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp GatheringReplayTest
    }

    Invoke-Step 'FarmingReplayTest' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp FarmingReplayTest
    }

    Invoke-Step 'CraftingMachineReplayTest' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp CraftingMachineReplayTest
    }

    Invoke-Step 'FishingReplayTest' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp FishingReplayTest
    }

    Invoke-Step 'MiningReplayTest' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp MiningReplayTest
    }

    Invoke-Step 'RestorationLoopReplayTest' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp RestorationLoopReplayTest
    }

    Invoke-Step 'BombsRingsGuildReplayTest' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp BombsRingsGuildReplayTest
    }

    Invoke-Step 'ExpandedFarmingReplayTest' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp ExpandedFarmingReplayTest
    }

    Invoke-Step 'RanchAnimalsPetReplayTest' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp RanchAnimalsPetReplayTest
    }

    Invoke-Step 'FishingGearCrabPotReplayTest' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp FishingGearCrabPotReplayTest
    }

    Invoke-Step 'ProfessionsLuckStardropReplayTest' {
        & $java '-Djava.awt.headless=true' -cp $runtimeCp ProfessionsLuckStardropReplayTest
    }
}

Write-Host 'ALL CHECKS PASSED' -ForegroundColor Green
