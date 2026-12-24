# OpenShift: one deploy, read from a recorded page

For the trainer. Everyone reads [recorded.md](recorded.md) together, part by part, for about 14 minutes. Nobody needs a cluster, a login or a network. The learners' own first deploy comes with the capstone.

1. Part 1: the build, and the first answer from the image. The slide "The build's log has Maven lines from this week" shows five of its lines.
2. Part 2: the Deployment.
3. Part 3: the service and the route.
4. Part 4: the two pods before the delete. Then the slide "Your turn: one pod is deleted. What comes next?"
5. The slide "Two pods again, and nobody typed a start command", or [recorded-result.md](recorded-result.md). Show it only when everyone has written a prediction.

Say of each part where it came from. The names in the parts differ from ours, because the parts come from different places.

Where the learners find the four objects:

| Object | Where |
|---|---|
| Deployment | part 2, the line `kind: Deployment` |
| service | part 3, the name under `SERVICES` |
| route | part 3, the line that `oc get route` prints |
| pod | part 4, each line under `NAME` |
