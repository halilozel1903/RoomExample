#!/usr/bin/env bash
source "$(dirname "$0")/lib.sh"

launch
shot people "Taylor Swift"
tap "Search"
adb shell input text "em"
sleep 2
shot search "Emma Stone"
tap "Emma Stone"
shot edit "Save"
