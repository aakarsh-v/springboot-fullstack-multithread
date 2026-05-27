export default function ConcurrencyExplainer() {
  return (
    <section className="card explainer">
      <h2>How multithreading works here</h2>
      <div className="explainer-grid">
        <div>
          <h3>Race condition</h3>
          <p>
            When two threads read the same balance and both withdraw before either saves,
            the account can end up wrong (double-spend).
          </p>
        </div>
        <div>
          <h3>Console demo</h3>
          <p>
            The Java CLI uses <code>synchronized</code> on <code>Account</code> so only one
            thread enters the withdraw method at a time.
          </p>
        </div>
        <div>
          <h3>Web API</h3>
          <p>
            Spring Boot uses <code>PESSIMISTIC_WRITE</code> on your account row in MySQL.
            Each withdrawal runs in its own transaction and waits for the row lock.
          </p>
        </div>
        <div>
          <h3>What you will see</h3>
          <p>
            Five threads start at nearly the same time (overlapping bars on the timeline),
            but withdrawals are applied one-by-one at the database — see execution order below.
          </p>
        </div>
      </div>
    </section>
  );
}
