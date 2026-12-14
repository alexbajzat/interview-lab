# Scale a Kubernetes API for the lunch rush

A checkout service calls the menu API every time a customer opens a cart. Yesterday a Pod disappeared just before lunch, and the two replicas struggled when traffic doubled. Trace how the service recovers, then configure CPU autoscaling in YAML and test it offline.

**0002-scale-kubernetes-api · Feature · Mid-level engineer · Intro to intermediate Kubernetes · 30 minutes**

## 0–7 min · Follow one request

From `project/`, use Ruby 2.6+ with its standard library. No install or cluster required.

```sh
./lab baseline
./lab pods
```

Expect a passing baseline and three snapshots. Read the [field guide](../project/README.md), [Service](../project/service.yaml) and [Deployment](../project/deployment.yaml).

- Trace `GET http://menu/42` from checkout in the same namespace to the container. Include both ports and the matching labels.
- Predict which Pod IPs can receive new connections at each snapshot. Run `./lab routes` to check. Explain why a Running Pod might receive none.

## 7–17 min · Configure the policy

Edit only [deployment.yaml](../project/deployment.yaml) and [hpa.yaml](../project/hpa.yaml) for the desired steady state.

- Target the API Deployment with an `autoscaling/v2` HorizontalPodAutoscaler (HPA). Keep 2–6 replicas and target **60% average CPU utilization**.
- A healthy replica uses **120m** CPU at the target. Derive its CPU request in millicores. Keep the 500m limit, image, labels, ports and probe.
- Let the HPA own replica count so reapplying the Deployment won't reset it. Run `./lab check`.

## 17–25 min · Predict, then test

For each independent sample, calculate utilization, the rounded-up recommendation and the bounded count before running `./lab scale`.

| Sample | Ready Pods | Mean CPU per Pod |
| --- | ---: | ---: |
| Quiet | 2 | 60m |
| Lunch | 2 | 200m |
| Promotion | 4 | 240m |

Add a [regression case](../project/cases.yaml) exactly at target with a replica count strictly between the bounds. Run `./lab test`. All checks should pass.

## 25–30 min · Explain the design

In [SUBMISSION.md](../SUBMISSION.md), record your predictions, arithmetic and test results. In a short handoff, distinguish a Pod from a container and a node, explain who replaced the missing Pod, and decide where to store a cart that must survive replacement. If the HPA wants six Pods but two are Pending with `Insufficient cpu`, what capacity is actually serving and what would you change? Assume the other four are Ready.

## Scoring

Correctness 35 · reasoning 15 · tests and evidence 25 · maintainable YAML 15 · clear handoff 10. Cluster setup, live migration and application code are out of scope. Ask for a hint or review when ready.
