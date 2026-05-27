export default function ThreadTimeline({ timeline }) {
  if (!timeline?.length) return null;

  const starts = timeline.map((e) => new Date(e.startedAt).getTime());
  const ends = timeline.map((e) => new Date(e.finishedAt).getTime());
  const min = Math.min(...starts);
  const max = Math.max(...ends);
  const span = Math.max(max - min, 1);

  return (
    <section className="card">
      <h2>Thread timeline</h2>
      <p className="muted">
        Each bar shows when a thread started and finished. Overlap means concurrent execution;
        staggered completion shows serialization at the database lock.
      </p>
      <div className="timeline-chart">
        {timeline.map((event) => {
          const left = ((new Date(event.startedAt).getTime() - min) / span) * 100;
          const width = Math.max(
            ((new Date(event.finishedAt).getTime() - new Date(event.startedAt).getTime()) / span) * 100,
            2,
          );
          return (
            <div key={`${event.customerName}-${event.threadName}-${event.executionOrder}`} className="timeline-row">
              <span className="timeline-label">{event.customerName}</span>
              <div className="timeline-track">
                <div
                  className={`timeline-bar ${event.success ? 'success' : 'failed'}`}
                  style={{ left: `${left}%`, width: `${width}%` }}
                  title={`${event.threadName} · ${event.durationMs}ms`}
                />
              </div>
              <span className="timeline-meta mono">{event.durationMs}ms</span>
            </div>
          );
        })}
      </div>
    </section>
  );
}
