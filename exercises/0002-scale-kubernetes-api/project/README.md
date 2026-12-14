# Field guide for the menu API

[Start with the brief](../BRIEF/SUMMARY.md). Run commands here with Ruby 2.6+ and its standard YAML library. No gems, credentials or network access are needed. The image is fictional. Do not apply these files to a cluster.

## Read the manifests in two directions

**How a request travels.** A Service gives callers in the same namespace a stable DNS name. Its `port` is the front door. Its `targetPort` points to a number or a named port on a Pod. Match **every** key in the Service selector against the Pod labels. For this Service, a matching Pod must also be Ready to receive normal new connections. The kubelet checks the HTTP readiness probe. A failed readiness check alone does not restart a container.

**How a replica gets there.** A node is a machine. The scheduler places a whole Pod on one node. A Pod can contain one or more containers sharing a network identity. Here each Pod runs one API container. A Deployment describes the Pod template and manages ReplicaSets. A ReplicaSet maintains the desired number of Pods. Replacing a Pod creates a new identity, even when the image stays the same.

## Read CPU numbers

- `1000m` means one CPU core. The scheduler uses **requests** to decide what fits. A CPU **limit** caps how much CPU time a container can use. The application can use more than its request.
- The HPA adjusts a workload's desired replica count using metrics. It does not provision nodes. In a cluster, resource metrics typically come from Metrics Server.
- For identical single-container Pods with complete metrics, **utilization (%) = 100 × mean CPU usage / CPU request**. Values over 100% are possible.
- **Raw count = round up(current replicas × utilization / target percentage)**. Then apply the minimum and maximum. For example, three replicas at 70% with a 50% target give 4.2, rounded up to five before bounds.
- In the HPA, `scaleTargetRef` identifies an object by API version, kind and name. The CPU metric uses resource name `cpu`, target type `Utilization` and an integer percentage. A Deployment’s optional `spec.replicas` field sets the desired count on apply. Keep the supplied HPA structure. Indent with spaces.

## Offline commands

| Command | What it checks or shows |
| --- | --- |
| `./lab baseline` | Checks the starter's Service, workload wiring and snapshot routing. Works before the HPA is filled in. |
| `./lab pods` | Shows simulated observations before deletion, during warm-up and after recovery. Names are shortened. |
| `./lab routes` | Computes eligible addresses for each snapshot from the Service and observed Pod state. |
| `./lab check` | Checks the assignment's YAML fields. An incomplete policy should fail. |
| `./lab scale` | Calculates the three independent samples with your settings. For an optional experiment, double only the request, predict how the same load will look, replay and restore it. |
| `./lab test` | Runs the baseline, policy checks and all cases. Append one row to `cases.yaml` using the existing keys. Use integers for replica counts, CPU in millicores and expected bounded count. |

The snapshots describe yesterday's incident. The scaling samples are separate, with all current replicas Ready. The model skips tolerance, startup effects, missing metrics, stabilization and rate limits. It predicts a desired count, not the time when capacity becomes available. Checks cover the supplied manifest structure, not the full Kubernetes API.

Further reading in the Kubernetes docs covers [Pods](https://kubernetes.io/docs/concepts/workloads/pods/), [Services](https://kubernetes.io/docs/concepts/services-networking/service/), [readiness](https://kubernetes.io/docs/concepts/workloads/pods/probes/), [resource requests](https://kubernetes.io/docs/concepts/configuration/manage-resources-containers/) and [HPA behavior](https://kubernetes.io/docs/concepts/workloads/autoscaling/horizontal-pod-autoscale/).
