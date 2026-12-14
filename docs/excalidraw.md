# Excalidraw workflow

## Connection

`.codex/config.toml` configures the official remote MCP at `https://mcp.excalidraw.com/mcp`. Open this repository as a trusted Codex project, then start a fresh session or restart the MCP connection. Use `/mcp` to inspect active servers. This configuration is project-scoped; it does not change your global settings.

The public endpoint's tool catalog was checked during repository setup on 2026-12-14. It advertised `read_me` and `create_view`; it also advertised app-visible export/checkpoint tools. Availability in a particular client still depends on that client's MCP/App support. Re-discover tools rather than assuming app-only tools are callable by the agent. The repository has no Excalidraw account credentials and does not require an Excalidraw+ workspace.

If the client does not load project configuration, add a Streamable HTTP MCP server named `excalidraw` with that URL in its MCP settings. For other clients, use their documented configuration format. The current conversation may need a restart before newly configured tools appear.

Sources: [official Excalidraw MCP repository](https://github.com/excalidraw/excalidraw-mcp), [Codex MCP configuration](https://developers.openai.com/codex/mcp/).

## Create and save

1. Ask the agent to draw the context or design appropriate to the current practice mode. It calls `read_me` and then the available drawing tool.
2. Keep the editable `.excalidraw` scene in `project/design/`. Do not rely solely on a chat view or share link. Export the latest scene after editing so the reviewer sees your changes.
3. Use `architecture.excalidraw` for your answer and `DECISIONS.md` for assumptions, capacity estimates, API/data model, failure behavior, and tradeoffs. If layout is important, save a PNG/SVG preview alongside it.
4. For local editing, open [Excalidraw](https://excalidraw.com), choose **Open** and load the scene, then save/export it back to the exercise. Repository files do not automatically synchronize with a browser drawing.

The scaffolder creates a valid empty scene for a system-design exercise. A generator may create a separate `context.excalidraw` if the brief needs a starting topology. It should not pre-solve the candidate's diagram.

## Review a user-created diagram

Save the latest scene to `project/design/architecture.excalidraw` and ask the agent to assess that exercise. A diagram drawn elsewhere can be copied into this location; its format must be native Excalidraw JSON.

```sh
python3 scripts/inspect_diagram.py exercises/0001-notifications/project/design/architecture.excalidraw
```

The helper summarizes actual active elements, labels, connections, and image metadata, without changing the file. The agent can review native scene data without a live MCP connection. A visual assessment additionally needs a visible rendered scene or an exported image. Diagrams that consist of an embedded image require that image to be inspected; element labels alone do not describe it.

If live tools are unavailable, continue with editable local files and state the limitation. Do not claim live drawing, synchronization, or visual review succeeded merely because configuration or JSON exists.
