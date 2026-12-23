# OpenShift: one deploy, watched

Your trainer runs this. Learners watch, and run nothing here: the first deploy of your own is on Monday.

There are two ways to show it. **A** needs a cluster. **B** needs none: it shows [recorded.md](recorded.md), which says where each part came from.

The service is Tuesday afternoon's starting copy, because it keeps its cases in memory and needs no database. The profile `dev` loads the sample cases, such as case 1042.

## A. On any OpenShift cluster

These commands follow OpenShift's own documentation for version 4.20. **Nobody has run them on a cluster for this course yet.** Run them once, from start to end, before the class, and keep what they print.

Needed: the `oc` program, a cluster you may use, a project in it, and a cluster that can reach github.com, registry.access.redhat.com and Maven's library server. The course's repository must be public, and hold week 3's day 2, or step 2 or 3 fails.

1. Sign in. Then make a project, or use the one you were given:

   ```sh
   oc login <cluster-url> --web
   oc new-project case-desk-demo
   ```

2. Say what should run. The part before `~` is the image that knows how to build Java. The part after it is the source:

   ```sh
   oc new-app --name=case-desk \
     registry.access.redhat.com/ubi9/openjdk-21~https://github.com/GitRollTraining/irs-bpa-to3-2027-01-11-exercises.git \
     --context-dir=week-03/day-02/exercise-02-the-contract-and-the-calendar \
     -e SPRING_PROFILES_ACTIVE=dev
   ```

3. Follow the build to its end. Look for `BUILD SUCCESS`, and then for lines about pushing the image:

   ```sh
   oc logs -f buildconfig/case-desk
   ```

4. Give the service an address for callers outside the cluster, and read it:

   ```sh
   oc create route edge case-desk --service=case-desk --port=8080
   oc get route case-desk
   ```

   In a browser, open `https://`, the address under `HOST/PORT`, and `/api/cases/1042`. On a practice cluster the browser may warn about the certificate.

5. Look at what is there:

   ```sh
   oc get deployment,pods,service,route
   ```

6. **Show slide 34 first, and ask about the two copies on it.** Slide 35 has the result. Then ask the same question about your own cluster, where one copy was asked for. Delete the running pod, and look twice:

   ```sh
   oc delete pod -l deployment=case-desk
   oc get pods
   oc get pods
   ```

   Look for a pod with a new name. The pod whose name ends in `-build` made the image, and has finished. Open the address again: with one copy, it may fail for some seconds, until the new pod is ready.

7. Show the same objects in the web console's **Topology** view.

8. Clear up, also before a second run: `oc delete all -l app=case-desk`

## B. With no cluster

Show [recorded.md](recorded.md) in this order:

1. Part 1: the build, and the first answer from the image.
2. Part 2: the Deployment.
3. Part 4: the service and the route.
4. Slide 34: the question about the deleted pod.
5. Part 3: the two pods before the delete.
6. [recorded-result.md](recorded-result.md), or slide 35: the pods after it. Open it only when everyone has written a prediction.

Say of each part where it came from. The names in the parts differ from ours, because the parts come from different places.

Where the learners find the four objects:

| Object | Where |
|---|---|
| Deployment | part 2, the line `kind: Deployment` |
| pod | part 3, each line under `NAME` |
| service | part 4, the name under `SERVICES` |
| route | part 4, the line that `oc get route` prints |
