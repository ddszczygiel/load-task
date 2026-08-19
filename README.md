1. no multi-currency support - assuming there is only one currency
2. not writing any scheduled jobs to clean the outstanding daily/weekly summaries or idempotency keys checks
3. normally I would go with some kind of base repository with set of basic operations (domain one + mappers) - here repos are simple and I don't think that's needed 
4. IDs - for now using pure String/Long values - those could be adjusted to inline wrappers to prevent ID mismatching - for now just keep them simple
5. running the app will produce the `run_result.txt` file
6. Current entry point is: `LoadFileRunner`