#!/bin/sh
# The pipeline's test step: every test, with a real database behind the service.
set -e
# On GitHub there is no local.properties, because Git never sees yours. The pipeline's own database is named here.
[ -f local.properties ] || cp ci/pipeline.properties local.properties
./mvnw -B test -Dspring.main.banner-mode=off -Dlogging.level.root=WARN
