# Provider adapter — first implementation

## Implemented

- NiRa-owned `ChatProvider` interface and provider-neutral request/response types in `core`.
- `ConversationEngine` creates a request from the NiRa system prompt, prior conversation and current user message.
- Cooperative cancellation can interrupt a blocking provider connection.
- Android `OpenAiCompatibleProvider` sends non-streaming chat-completions requests over HTTPS.
- HTTP cleartext is disabled globally and allowed only for loopback local-model endpoints.
- API key is supplied to the adapter at runtime and is not persisted by the config class.
- Provider error messages avoid echoing raw response bodies, request URLs or authorization headers.

## Deliberate limitations

- No streaming transport yet; the full answer is currently delivered as one stream callback.
- No tool-call serialization or execution.
- No provider failover/router.
- No provider settings UI or encrypted key storage.
- The current app composer is not wired to this adapter.
- No live provider request or Android device test has been run.

## Security constraints

- Production remote endpoints must use HTTPS.
- Local HTTP is restricted to `localhost` and `127.0.0.1`.
- Redirects are disabled to avoid forwarding authorization headers to another host.
- Do not log provider keys, authorization headers, raw error bodies or full request payloads.
- Before adding provider settings, implement Android Keystore-backed secret storage and explicit user-controlled configuration.

## Next implementation step

Add encrypted provider credential storage and a provider setup screen. Only after a user explicitly configures a provider should the NiRa composer call `ConversationEngine` on a background executor and render the response. Add streaming and tool-call support as separate tested increments.
