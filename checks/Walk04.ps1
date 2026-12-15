# Isolated preview package only. Run on a 2424x1080 landscape Pixel 9 test emulator.
param([Parameter(Mandatory=$true)][ValidatePattern('^emulator-[0-9]+$')][string]$Serial,[ValidateRange(1,9)][int]$From=1,[ValidateRange(1,9)][int]$To=9,[switch]$ResetTestProgress)
$ErrorActionPreference='Stop'
if ($From -gt $To) { throw "Invalid mission range" }
if ($From -eq 1 -and !$ResetTestProgress) { throw "This walkthrough resets the entire preview save. Use -ResetTestProgress only on a disposable emulator." }
$dir=Join-Path $PSScriptRoot '../release/v0.4/screens'
$pkg='city.debug.demo.preview'
function Assert-Preview {
    $focus=adb -s $Serial shell dumpsys window | Select-String 'mCurrentFocus='
    if($focus -notmatch 'city\.debug\.demo\.preview/'){throw 'Only use a dedicated preview emulator in the foreground'}
}
Assert-Preview
function Test-Scene([string]$name,[string]$actions) {
    $commands=foreach($s in $actions.Split(';')){
        $n=$s.Trim().Split(' ')
        if ($n.Length -eq 1){"sleep $s"}
        else {
            $u=([int]$n[0]+96)*4
            $v=([int]$n[1]+13)*4
            if($n.Length -eq 2){"input tap $u $v; sleep 0.24"}
            else {
                $endX=([int]$n[2]+96)*4
                $endY=([int]$n[3]+13)*4
                "input swipe $u $v $endX $endY 400; sleep 0.24"
            }
        }
    }
    adb -s $Serial shell "$($commands -join '; '); screencap -p /data/local/tmp/dc3.png"
    adb -s $Serial pull /data/local/tmp/dc3.png "$dir/$name.png" 2>&1 | Out-Null
    Write-Output "Captured $name"
}
function Assert-Progress([int]$mask,[int]$cafe=3,[int]$delivery=3,[int]$lab=-1,[int]$passes=0){
    [xml]$data=adb -s $Serial shell run-as $pkg cat shared_prefs/shift1.xml
    $bits=[int]$data.SelectSingleNode("//int[@name='district']").value
    $a=[int]$data.SelectSingleNode("//int[@name='pass0']").value
    $b=[int]$data.SelectSingleNode("//int[@name='pass1']").value
    $v=[math]::Floor([int]$data.SelectSingleNode("//int[@name='lab$lab']").value/18)
    if($bits -ne $mask -or $a -ne $cafe -or $b -ne $delivery -or ($lab -ge 0 -and $v -ne $passes)){
        throw "Unexpected progress: district $bits cafe $a delivery $b lab $lab bits $v"
    }
    Write-Output "PASS district $bits cafe $a delivery $b lab $lab bits $v"
}
function Repair([int]$id,[int]$y1,[int]$y2){
    if($id -ne 2){
        Test-Scene "lesson-$id" '330 210;210 48;55 217'
        Test-Scene "compare-$id" '321 216'
        Test-Scene "read-$id" '321 216;143 104'
        Test-Scene "code-$id" "315 220;282 $y1 110 94;364 $y2 109 155;185 217"
    } else {
        Test-Scene "code-$id" "330 210;282 $y1 110 94;364 $y2 109 155;185 217"
    }
    Test-Scene "live-$id" '317 220'
}
function Meet([int]$id,[double]$wait){
    $winY=if($id -eq 5 -or $id -eq 6){75}else{206}
    $chatY=if($id -eq 4 -or $id -eq 5){86}else{217}
    Test-Scene "talk-$id" "310 $winY;$wait"
    Test-Scene "street-$id" "316 $chatY;2.7"
    Test-Scene "device-$id" '450 218;1.3'
}
if($From -le 1 -and $To -ge 1){
    Test-Scene fresh '477 11;356 216;298 180;0.4'
    Test-Scene coffee-talk '63 87;1.2'
    Test-Scene coffee-order '316 215;140 121;0.65;52 115;119 201;123 101;122 204'
    Test-Scene lesson-1 '324 204;321 216'
    Test-Scene read-1 '321 216;321 216;246 100'
    Test-Scene coffee-trace '315 220;185 220;185 220'
    Test-Scene coffee-retry '90 102 90 139;320 220;140 125;0.6;196 108;116 208'
    Assert-Progress 0 0 0
    Test-Scene coffee-repair '320 204;88 139 88 175;183 220;183 220;183 220'
    Test-Scene coffee-repeat '320 220;140 125;0.6;52 108;116 208;52 108;116 208'
    Assert-Progress 0 1 0
    Test-Scene coffee-open '125 108;116 208;0.5'
    Assert-Progress 0 3 0
}
if($From -le 2 -and $To -ge 2){
    Meet 2 1.4
    Test-Scene 'fault-2' '60 145;0.4'
    Test-Scene lesson-2 '330 210;321 216'
    Test-Scene 'hint' '321 216;321 216;36 219'
    Test-Scene 'draft-2' '36 219;282 88;182 215'
    Test-Scene 'wrong-2' '330 220;135 144;0.4'
    Assert-Progress 0 3 0 1 0
    Repair 2 88 168
    Test-Scene 'repeat-2' '60 145;60 145;0.4'
    Assert-Progress 0 3 0 1 1
    adb -s $Serial shell am force-stop $pkg
    adb -s $Serial shell am start -W -n "$pkg/city.debug.demo.MainActivity" | Out-Null
    Test-Scene 'restore-2' '1;450 218;1'
    Test-Scene 'pass-2' '135 145;210 145;0.5'
    Assert-Progress 2 3 0
}
if($From -le 3 -and $To -ge 3){
    Meet 3 4
    Test-Scene 'fault-3' '64 97;114 212;3'
    Test-Scene lesson-3 '338 204;321 216'
    Test-Scene read-3 '321 216;321 216;375 175'
    Test-Scene intent-fault '315 220;192 218;194 218'
    Test-Scene misroute '120 140 304 130;317 213;450 218;0.6;66 95;96 211;3'
    Assert-Progress 2 3 0
    [xml]$route=adb -s $Serial shell run-as $pkg cat shared_prefs/shift1.xml
    if($route.SelectSingleNode("//string[@name='out1']").InnerText -ne '春日花房'){throw 'Wrong route was not exercised'}
    Test-Scene mapping '340 202;120 99 294 139;180 222;180 222'
    Test-Scene book '330 221;450 218;0.6;65 108;115 210;2.6'
    Assert-Progress 2 3 1
    Test-Scene delivery-open '223 206;175 106;104 209;3'
    Assert-Progress 2
}

if($From -le 4 -and $To -ge 4){
    Meet 4 3.6
    Test-Scene 'fault-4' '134 207'
    Repair 4 168 168
    Test-Scene 'timer' '134 207;214 207;214 207;0.55'
    Assert-Progress 2 3 3 3 3
    Test-Scene 'pass-4' '54 207;134 207'
    Assert-Progress 10
}
if($From -le 5 -and $To -ge 5){
    Meet 5 2.6
    Test-Scene 'fault-5' '54 207'
    Repair 5 168 168
    Test-Scene 'layout' '54 207;214 207'
    Assert-Progress 10 3 3 4 5
    Test-Scene 'pass-5' '134 207'
    Assert-Progress 26
}
if($From -le 6 -and $To -ge 6){
    Meet 6 2.5
    Test-Scene 'fault-6' '130 104'
    Repair 6 128 128
    Test-Scene 'shelf' '130 139;130 104;134 61;130 104;214 61;130 104'
    Assert-Progress 26 3 3 5 3
    Test-Scene 'pass-6' '130 139'
    Assert-Progress 58
}
if($From -le 7 -and $To -ge 7){
    Meet 7 4
    Test-Scene 'fault-7' '211 101'
    Repair 7 168 128
    Test-Scene 'menu' '211 101;218 60;180 101;164 139;180 101'
    Assert-Progress 58 3 3 6 3
    Test-Scene 'pass-7' '164 176'
    Assert-Progress 122
}
if($From -le 8 -and $To -ge 8){
    Meet 8 1.8
    Test-Scene 'fault-8' '46 136'
    Repair 8 128 168
    Test-Scene 'meter' '46 94;46 136;0.65'
    Assert-Progress 122 3 3 7 3
    Test-Scene 'pass-8' '46 178'
    Assert-Progress 250
}
if($From -le 9 -and $To -ge 9){
    Meet 9 3.2
    Test-Scene 'fault-9' '80 166;80 99'
    Repair 9 88 168
    Test-Scene 'split' '80 166;80 99;151 60;80 166'
    Assert-Progress 250 3 3 8 3
    Test-Scene 'stack' '84 60;80 132;80 178'
    Test-Scene 'pass-9' '80 99'
    Assert-Progress 506
    Test-Scene 'east' '66 208;383 141;2.8'
    Test-Scene 'map' '70 16'
    Test-Scene 'revisit' '350 208;3.6;310 215;80 166;80 99'
    Assert-Progress 506
    adb -s $Serial shell am force-stop $pkg
    adb -s $Serial shell am start -W -n "$pkg/city.debug.demo.MainActivity" | Out-Null
    Test-Scene 'finish' '1.3'
    Assert-Progress 506
    [xml]$save=adb -s $Serial shell run-as $pkg cat shared_prefs/shift1.xml
    if ([int]$save.SelectSingleNode("//int[@name='lessonsShown']").value -ne 511) {throw 'Missing tutorial'}
    Write-Output 'PASS all nine lesson flags after relaunch'
}


