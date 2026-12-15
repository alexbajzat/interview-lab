#!/usr/bin/env python3
"""Compare the candidate query with the original on a private PostgreSQL cluster."""
import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parent
CASES = [(7, "2026-10-17"), (61, "2026-10-23"), (99, "2026-10-17"), (7, "2026-12-01")]
COLUMNS = ("Shared Hit Blocks", "Shared Read Blocks")


def main():
    for binary in ("initdb", "pg_ctl", "psql"):
        if not shutil.which(binary):
            raise SystemExit(f"Missing {binary}. Add PostgreSQL 14+ bin to PATH.")
    with tempfile.TemporaryDirectory(prefix="inbox-", dir="/tmp") as tmp:
        data = str(Path(tmp) / "db")
        # No inherited PGHOST, PGDATABASE, service, or client startup options.
        env = {"PATH": os.environ["PATH"], "LC_ALL": "C", "TZ": "UTC", "HOME": tmp}

        def run(*cmd, sql=None):
            return subprocess.run(cmd, input=sql, text=True, env=env, cwd=tmp,
                                  stdout=subprocess.PIPE, check=True).stdout.strip()

        def db(sql, q=7, day="2026-10-17"):
            return run("psql", "-XqAt", "-h", tmp, "-U", "lab", "-d", "postgres",
                       "-v", "ON_ERROR_STOP=1", "-v", f"queue_id={q}", "-v", f"day={day}",
                       sql="SET max_parallel_workers_per_gather=0;\n" + sql)

        def rows(query):
            return [db(query, q, d) for q, d in CASES]

        def measure(title, query, q, day):
            print(f"\n{title} | queue {q}, {day}")
            db(query, q, day)  # Warm up before reporting.
            print(db("EXPLAIN (ANALYZE, BUFFERS, TIMING OFF) " + query, q, day))
            plan = json.loads(db("EXPLAIN (ANALYZE, BUFFERS, TIMING OFF, FORMAT JSON) "
                                 + query, q, day))[0]["Plan"]
            blocks = sum(plan[key] for key in COLUMNS)
            print(f"Root shared blocks (second measurement): {blocks}")
            return blocks

        run("initdb", "-D", data, "-U", "lab", "--auth-local=trust", "--auth-host=reject",
            "--no-locale", "-E", "UTF8", "--no-sync")
        ctl = ("pg_ctl", "-D", data, "-w")
        run(*ctl, "start", "-l", str(Path(tmp) / "server.log"), "-o",
            f"-c listen_addresses='' -k {tmp} -c jit=off")
        try:
            db((ROOT / "seed.sql").read_text())
            base = (ROOT / "baseline.sql").read_text()
            candidate = (ROOT / "query.sql").read_text()
            expected = rows(base)
            before = [measure("Original", base, *case) for case in CASES[:2]]
            db((ROOT / "index.sql").read_text() + "\nANALYZE ticket;")
            after = [measure("Candidate", candidate, *case) for case in CASES[:2]]
            correct = True
            for case, want, got in zip(CASES, expected, rows(candidate)):
                print(f"{case}: {'PASS' if want == got else 'FAIL'} ({len(want.splitlines())} expected)")
                correct &= want == got
            print(f"Shared blocks: {before} -> {after}. Budget: 150 per queue.")
            if not correct or max(after) > 150:
                raise SystemExit("Check failed. Review the rows and the plan above.")
            print("PASS")
        finally:
            run(*ctl, "stop", "-m", "immediate")


if __name__ == "__main__":
    main()
