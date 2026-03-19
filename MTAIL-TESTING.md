# mtail Testing Guide

## Quick Ways to Test mtail

### 1. Append lines directly to the log file

mtail tails the file in real-time, so just append lines and it processes them immediately:

```bash
# Write test log lines into the Docker volume:
docker compose exec app sh -c 'echo "2026-03-12T16:50:00.000 INFO [test001] ==== api start ====" >> /var/log/app/app.log'
docker compose exec app sh -c 'echo "2026-03-12T16:50:00.000 INFO [test001] the person: TestUser" >> /var/log/app/app.log'
docker compose exec app sh -c 'echo "2026-03-12T16:50:00.100 INFO [test001] step 1 start" >> /var/log/app/app.log'
docker compose exec app sh -c 'echo "2026-03-12T16:50:00.600 INFO [test001] step 1 end" >> /var/log/app/app.log'
docker compose exec app sh -c 'echo "2026-03-12T16:50:00.700 INFO [test001] ==== api end ====" >> /var/log/app/app.log'

# Check metrics immediately:
curl -s localhost:3903/metrics | grep test001
```

No need to restart anything — mtail picks up new lines instantly.

### 2. Run mtail locally with `--one_shot` (fastest for development)

`--one_shot` reads the entire file, processes all lines, prints metrics to stdout, then exits. No tailing, no waiting.

```bash
# Create a test log file
cat > /tmp/test.log << 'EOF'
2026-03-12T16:50:00.000 INFO [aaa111] ==== api start ====
2026-03-12T16:50:00.000 INFO [aaa111] the person: Alice
2026-03-12T16:50:00.100 INFO [aaa111] step 1 start
2026-03-12T16:50:00.600 INFO [aaa111] step 1 end
2026-03-12T16:50:00.600 INFO [aaa111] step 2 start
2026-03-12T16:50:00.900 INFO [aaa111] step 2 end
2026-03-12T16:50:01.000 INFO [aaa111] the api has been finish. duration: 1 seconds.
2026-03-12T16:50:01.000 INFO [aaa111] ==== api end ====
2026-03-12T16:50:02.000 INFO [bbb222] ==== api start ====
2026-03-12T16:50:02.000 INFO [bbb222] the person: Bob
2026-03-12T16:50:02.100 INFO [bbb222] step 1 start
2026-03-12T16:50:02.400 INFO [bbb222] step 1 end
2026-03-12T16:50:02.400 INFO [bbb222] step 2 start
2026-03-12T16:50:02.500 ERROR [bbb222] api failed at step 2: timeout
2026-03-12T16:50:02.500 INFO [bbb222] ==== api end ====
EOF

# Run mtail in one-shot mode:
docker run --rm \
  -v $(pwd)/mtail/prog.mtail:/etc/mtail/prog.mtail:ro \
  -v /tmp/test.log:/var/log/app/app.log:ro \
  ghcr.io/google/mtail:latest \
  --progs /etc/mtail/prog.mtail \
  --logs /var/log/app/app.log \
  --one_shot
```

This dumps all metrics to stdout and exits — instant feedback.

### 3. Recommended Development Workflow

```
Edit mtail/prog.mtail
    ↓
Edit /tmp/test.log (add edge cases)
    ↓
docker run --rm ... --one_shot    ← instant results
    ↓
Check output, iterate
```

No need to restart docker compose, no need to send HTTP requests. Just edit files and re-run.

### 4. Useful Debug Endpoints

When mtail is running in Docker, these endpoints help debug:

| Endpoint | Description |
|---|---|
| `http://localhost:3903/metrics` | Prometheus metrics output |
| `http://localhost:3903/progz` | List loaded programs |
| `http://localhost:3903/progz?prog=prog.mtail` | Program details, regexps, and **runtime errors** |

Check `/progz?prog=prog.mtail` when your metrics aren't showing up — it shows the last runtime error at the bottom.
