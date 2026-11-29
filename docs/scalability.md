# Scalability Plan

The goal is to preserve the simple deployable monolith until measurements or organizational needs justify more
complexity:

1. Establish baseline metrics and observe query latency, database load, error rate, and traffic before optimizing.
2. Tune PostgreSQL queries with `EXPLAIN ANALYZE`, add indexes for measured hot filters, and retain pagination.
   Consider normalized skills if exact skill matching or skill analytics become important.
3. Use PostgreSQL full-text search or a dedicated search engine if measured search latency or relevance is no longer
   adequate.
4. Scale the stateless Spring Boot application horizontally behind a load balancer. Add caching or read replicas only
   when read patterns and measurements justify them.
5. Introduce background jobs/queues for expensive imports or notifications when those capabilities are required.
6. Add production identity and authorization, audit logging, privacy/retention controls, rate limiting, backups,
   monitoring, and tracing as real users and candidate data increase.
7. Split a bounded context into a service only when independent scaling, separate team ownership/release cadence, or
   reliability isolation provides a concrete benefit. Account for network failures, data ownership, consistency,
   deployment, and observability costs before doing so.

The initial architecture remains a modular monolith. Microservices are an evolution option, not a starting
requirement.
