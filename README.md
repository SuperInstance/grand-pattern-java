# grand-pattern-java

Java Grand Pattern toolkit — standalone cellular graph intelligence.

## Components

- **Vibe** — 16-dimensional vibe vector with blend, diffuse, description, and energy
- **VectorDb** — lightweight vector database for perception/prediction
- **Jepa** — prediction engine with surprise, conservation, and garbage collection
- **Murmur** — gossip packets with TTL, decay, and log levels
- **TickSchedule** — BPM-based scheduling with swing and T-minus events
- **Signal** — signal routing with deadband filtering
- **Room** — composes Vibe + Jepa + Murmur
- **CellGraph** — full graph: tick, gossip, fleet vibe, anomaly detection

## Build

```bash
mvn test
```

Or without Maven:
```bash
javac -d out src/main/java/com/superinstance/grandpattern/*.java
```

## License

MIT
