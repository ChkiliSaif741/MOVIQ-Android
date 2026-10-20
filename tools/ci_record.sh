#!/bin/bash
# CI only: boot the emulator (same setup as the tour) and record one slice of the replay.
# Args: <tabs> <flows>
export TOUR_MODE=record RECORD_TABS="$1" RECORD_FLOWS="$2"
bash tools/ci_emulator.sh
