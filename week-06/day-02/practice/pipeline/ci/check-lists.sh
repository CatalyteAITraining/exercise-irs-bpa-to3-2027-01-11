#!/bin/sh
# Looks at every parcel in lists/. A parcel has a number and a weight. Ends with code 1 when a weight is missing.
bad=$(grep -n ',$' lists/*.csv)
if [ -n "$bad" ]; then echo "No weight: $bad"; exit 1; fi
echo "Every parcel has a weight."
