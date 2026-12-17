# Excalidraw workflow

## Connection

Discover the client's available tools. Live drawing is optional. If the user wants it, the official Excalidraw MCP endpoint is `https://mcp.excalidraw.com/mcp` over Streamable HTTP. Client settings and tool availability vary. A skill install alone does not configure a server. Confirm availability before use and respect the user's sharing preferences.

See the [official Excalidraw MCP repository](https://github.com/excalidraw/excalidraw-mcp).

## Create and save

1. Ask the agent to draw the context or design appropriate to the current practice mode. It calls `read_me` and then the available drawing tool.
2. Keep the editable `.excalidraw` scene in `project/design/`. Do not rely solely on a chat view or share link. Export the latest scene after editing so the reviewer sees your changes.
3. Use `architecture.excalidraw` for your answer and `DECISIONS.md` for assumptions, capacity estimates, API/data model, failure behavior, and tradeoffs. If layout is important, save a PNG/SVG preview alongside it.
4. For local editing, open [Excalidraw](https://excalidraw.com), choose **Open** and load the scene, then save/export it back to the exercise. Repository files do not automatically synchronize with a browser drawing.

The scaffolder creates a valid empty scene for a system-design exercise. A generator may create a separate `context.excalidraw` if the brief needs a starting topology. It should not pre-solve the candidate's diagram.

## Review a user-created diagram

Save the latest scene to `project/design/architecture.excalidraw` and ask the agent to assess that exercise. A diagram drawn elsewhere can be copied into this location; its format must be native Excalidraw JSON.

```sh
python3 "$SKILL_DIR/scripts/inspect_diagram.py" "$EXERCISE/project/design/architecture.excalidraw"
```

The helper summarizes actual active elements, labels, connections, and image metadata, without changing the file. The agent can review native scene data without a live MCP connection. A visual assessment additionally needs a visible rendered scene or an exported image. Diagrams that consist of an embedded image require that image to be inspected; element labels alone do not describe it.

If live tools are unavailable, continue with editable local files and state the limitation. Do not claim live drawing, synchronization, or visual review succeeded merely because configuration or JSON exists.
