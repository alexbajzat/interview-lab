# Design an autonomous query cache agent

A marketplace wants to reduce PostgreSQL load before a sale. Design an agent that learns from live traffic, changes which query results a proxy caches, and checks whether each change helped. Draw the design and walk through one decision from observation to outcome.

**0003-design-query-cache-agent · System design · Mid-level · Language-agnostic · 30 minutes**

Inspired by [CAST AI’s query cache](https://cast.ai/database-optimization/#feature-query-cache). The workload, targets and agent behavior below are fictional.

## 0–5 min · Set the target

One region, 100 stores, one PostgreSQL primary. All traffic goes through an existing proxy. Each request is a single autocommit statement. You can change the proxy, but application code and the database schema are fixed.

| Peak traffic | Statements/s | Contract |
| --- | ---: | --- |
| Product description by store and SKU | 6,000 | A committed change must be visible within 5 seconds |
| Stock check at checkout | 3,000 | Must read from the primary |
| Product and stock updates | 1,000 | Preserve database write semantics |

Stores reuse SKU numbers. In a peak trace, 65% of description reads repeat the same store and SKU within five seconds.

**Goal** — Reduce reads reaching PostgreSQL by 30% at peak while adding at most 2 ms p99 overhead on uncached reads. Estimate the required description hit rate. What can the trace tell you about feasibility?

## 5–13 min · Draw the request path

Trace a miss, a hit, a stock check and a product update. Show how you identify reusable results, isolate stores and enforce freshness. Explain what happens if the agent goes offline.

## 13–22 min · Give the agent authority

Start in observation-only mode. Walk through one change the agent can make autonomously. Sketch one tool call and the state the agent retains. Which decisions, if any, need a model? What prevents an unsafe action even if the agent requests it? Give measurable criteria for keeping or reversing the change and compare one alternative.

## 22–27 min · Handle a production incident

<details>
<summary>Open at minute 22</summary>

A description read starts at 12:00:00. An update commits at 12:00:01. The first read returns the old value at 12:00:03. At 12:00:07 a new request still gets the old value. Trace a possible cause, your immediate response and how you would verify recovery.

</details>

## 27–30 min · Summarize

Use the [blank Excalidraw scene](../project/design/architecture.excalidraw) and [decision notes](../project/design/DECISIONS.md). Link both in [your submission](../SUBMISSION.md). Bullets suffice. [Setup](../project/README.md) requires no runtime. Skip implementation, SQL parsing internals and model training.

**Scoring** — Coverage 20%, tradeoffs 25%, quantitative reasoning 15%, architecture and reliability 25%, communication 15%.
