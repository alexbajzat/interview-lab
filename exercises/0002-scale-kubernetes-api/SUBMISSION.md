# Menu API handoff

## Request path and Pod replacement

_From checkout to the container, including ports and labels._

| Snapshot | Predicted eligible IPs | Observed IPs | Why? |
| --- | --- | --- | --- |
| Before | | | |
| Warming | | | |
| Recovered | | | |

_Explain Pod, container, node, readiness and who replaced the missing Pod._

## Autoscaling

_Show how you chose the request and explain the role of the limit. What controls the replica count after your change?_

| Sample | Utilization math | Rounded count | Bounded count | Observed |
| --- | --- | --- | --- | --- |
| Quiet | | | | |
| Lunch | | | | |
| Promotion | | | | |

## Validation

_What does your added case protect against? Record commands and outcomes._

## Design decisions

_Where should cart state live and why? What happens when two Pods cannot be scheduled, and what would you do?_
