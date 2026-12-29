# Architecture Notes

`ProductController` owns the public HTTP contract and converts domain objects to `ProductResponse`. `iProductService` is the mode-independent boundary. Configuration creates one implementation based on `catalog.service.mode`:

- `storage` uses `ProductRepo` and the active profile database.
- `fakestore` uses `FakeStoreApiClient`, which owns the base URL and timeout-configured `RestTemplate`.

The shared interface keeps the controller independent from the provider. The tradeoff is that provider-specific behavior, such as FakeStore's simulated writes, must be documented instead of being presented as durable persistence.

The default demo profile uses H2 and `create-drop` for reproducibility. The optional MySQL profile uses `validate` and explicit environment variables to avoid accidental schema mutation.

Malformed or unavailable upstream calls become a generic `502` response. No automatic retry is configured.

The FakeStore `RestTemplate` uses Spring's JDK HTTP request factory because its default transport cannot send PATCH. Connect and read timeouts remain bounded. A null list response is treated as an upstream failure; a valid empty JSON array remains a successful empty catalog.

Simple Hinglish: client `/products/7` call karta hai; controller request validate karta hai; selected service ya repository/H2 se read karta hai, ya FakeStore client se HTTP call karta hai; controller stable response DTO bhejta hai. FakeStore fail ya timeout ho to client ko sanitized `502` milta hai. Storage mode mein missing row `404` hai. FakeStore POST/PATCH provider ke simulated replies hain; storage POST/PATCH H2 mein save hote hain.
