# What the OpenShift demo shows, with no cluster

Four parts. The first is ours, recorded. The others are copied from Red Hat's own material, where the application is called `hello-openshift` or `parksmap`. These four parts were made without a cluster of our own. What a real cluster did with our service is at the end of the result's page.

Read them in order, and stop at the end of part 4.

## 1. From source to an image

**Ours.** Made on 2026-12-23 with `s2i` 1.6.4, the program behind this kind of build, on one machine and without a cluster. The source is Tuesday afternoon's starting copy, and the builder is Red Hat's image `ubi9/openjdk-21`. The command, without two options that only our machine needed:

```sh
s2i build . registry.access.redhat.com/ubi9/openjdk-21:latest case-desk:1
```

Eight of its lines. The whole log, without the download lines, is in [s2i-build.log](s2i-build.log):

```text
INFO Performing Maven build in /tmp/src
INFO Using Apache Maven 3.9.9 (Red Hat 3.9.9-13)
[INFO] Compiling 34 source files with javac [debug parameters release 21] to target/classes
[INFO] Building jar: /tmp/src/target/case-desk-0.0.1-SNAPSHOT.jar
[INFO] BUILD SUCCESS
[INFO] Total time:  13.893 s
INFO Copying deployments from target to /deployments...
Build completed successfully
```

Nobody wrote down the steps that make the image. The builder found `pom.xml`, ran Maven and copied the jar. It skipped the tests, so this build says nothing about them. On 2026-12-24 a real cluster built the same source: these eight lines came again, except for the time, which was 20.239 s, and the last line, which was `Push successful`.

The new image was then started as an ordinary container with `SPRING_PROFILES_ACTIVE=dev`. The ends of two lines of [its log](container-start.log):

```text
casedesk.CaseDeskApplication             : The following 1 profile is active: "dev"
casedesk.CaseDeskApplication             : Started CaseDeskApplication in 1.588 seconds (process running for 1.877)
```

A request to it, and the answer:

```text
GET /api/cases/1042

HTTP/1.1 200 
Content-Type: application/json
Content-Length: 122
Date: Wed, 23 Dec 2026 08:55:20 GMT

{"caseId":1042,"returnNo":"R-1001","issue":"income mismatch","status":"open","openedOn":"2026-06-02","balanceDue":1250.00}
```

## 2. What should run, written down

**From the OpenShift 4.20 documentation**, "Deployments". The line to look at is `replicas: 1`.

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: hello-openshift
spec:
  replicas: 1
  selector:
    matchLabels:
      app: hello-openshift
  template:
    metadata:
      labels:
        app: hello-openshift
    spec:
      containers:
      - name: hello-openshift
        image: openshift/hello-openshift:latest
        ports:
        - containerPort: 80
```

## 3. An address for callers outside

**From the OpenShift 4.20 documentation**, "Expose the front-end service".

```text
$ oc create route edge parksmap --service=parksmap
$ oc get route parksmap
NAME        HOST/PORT                                                   PATH   SERVICES   PORT       TERMINATION   WILDCARD
parksmap    parksmap-user-getting-started.apps.cluster.example.com             parksmap   8080-tcp   edge          None
```

Read the last two lines like a table. Under `HOST/PORT` is the web address for callers outside. Under `SERVICES` is the service that it leads to.

## 4. A pod is deleted

**From the OpenShift Starter Guides**, the page on scaling and self healing, written by Red Hat. The page does not say which version it was run on, and its newest change is from 2023. Two copies were asked for:

```text
$ oc get pods
NAME                        READY   STATUS    RESTARTS   AGE
parksmap-65c4f8b676-fxcrq   1/1     Running   0          92s
parksmap-65c4f8b676-k5gkk   1/1     Running   0          24m
```

Each line is one pod. Its name begins with the Deployment's name, and the cluster adds the rest. `1/1` under `READY` means that the pod's one container is ready. `RESTARTS` counts how often that container was started again inside the same pod. `AGE` says how long ago the pod was made.

**Stop here.** Somebody types `oc delete pod parksmap-65c4f8b676-k5gkk`. What will the list show afterwards? Write it down first.

The result is on a page of its own, [recorded-result.md](recorded-result.md), so that nobody sees it too early.

## Where parts 2 to 4 came from

Both are published under the Apache License 2.0. The commands and their output are copied unchanged. The `$` before a starter guide command is ours.

- OpenShift documentation, branch `enterprise-4.20`, commit `6ad5b64042a6`: `modules/deployments-kube-deployments.adoc` and `modules/getting-started-cli-creating-route.adoc`, at <https://github.com/openshift/openshift-docs>
- OpenShift Starter Guides, commit `2ead310247e6`: `workshop/content/parksmap-scaling.adoc`, at <https://github.com/openshift-labs/starter-guides>
