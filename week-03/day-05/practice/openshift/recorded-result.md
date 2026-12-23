# The result: a pod was deleted

The end of part 3 of [recorded.md](recorded.md). Open it only after the class has written a prediction.

**From the OpenShift Starter Guides**, the page on scaling and self healing, written by Red Hat. The ages show that this list is about three minutes later than the one in part 3.

```text
$ oc delete pod parksmap-65c4f8b676-k5gkk && oc get pods
pod "parksmap-65c4f8b676-k5gkk" deleted
NAME                        READY   STATUS    RESTARTS   AGE
parksmap-65c4f8b676-bjz5g   1/1     Running   0          13s
parksmap-65c4f8b676-fxcrq   1/1     Running   0          4m48s
```

Two again. One name is new, and nobody typed a command to start it.
