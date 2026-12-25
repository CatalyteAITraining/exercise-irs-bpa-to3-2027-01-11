# The result: a pod was deleted

The end of part 4 of [recorded.md](recorded.md). Open it only after the class has written a prediction.

**From the OpenShift Starter Guides**, the page on scaling and self healing, written by Red Hat. The ages show that this list is about three minutes later than the one in part 4.

```text
$ oc delete pod parksmap-65c4f8b676-k5gkk && oc get pods
pod "parksmap-65c4f8b676-k5gkk" deleted
NAME                        READY   STATUS    RESTARTS   AGE
parksmap-65c4f8b676-bjz5g   1/1     Running   0          13s
parksmap-65c4f8b676-fxcrq   1/1     Running   0          4m48s
```

Two again. One name is new, and nobody typed a command to start it.

**The same with our own service.** On 2026-12-24 a real cluster built Tuesday afternoon's service from its source, and ran two copies. We deleted one. Only the project's name was changed:

```text
$ oc get pods -l app=case-desk
NAME                         READY   STATUS    RESTARTS   AGE
case-desk-6cb758b54b-ph7fh   1/1     Running   0          38s
case-desk-6cb758b54b-zqfgp   1/1     Running   0          38s

$ oc delete pod/case-desk-6cb758b54b-zqfgp
pod "case-desk-6cb758b54b-zqfgp" deleted from case-desk-project namespace

$ oc get pods -l app=case-desk
NAME                         READY   STATUS    RESTARTS   AGE
case-desk-6cb758b54b-dk76c   1/1     Running   0          2s
case-desk-6cb758b54b-ph7fh   1/1     Running   0          40s
```

The new copy says `1/1` after 2 seconds, and its program needed about 6 seconds to start, says its log. We hadn't told the cluster how to ask the program whether it is ready, so it only saw that the container runs. How to tell it comes in week 6.
