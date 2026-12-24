# Provider adapter — first implementation

## Implemented

- NiRa-owned `ChatProvider` interface and provider-neutral request/response types in `core`.
- `ConversationEngine` assembles the NiRa system prompt, prior in-memory turns and current user message.
- Cooperative cancellation can interrupt a blocking provider connection.
- Android `OpenAiCompatibleProvider` sends non-streaming chat-completions requests over HTTPS.
- HTTP cleartext is disabled globally and allowed only for loopback local-model endpoints.
- API key is supplied to the adapter at runtime and stored separately using Android Keystore-backed encrypted storage.
- NiRa has a dedicated provider settings screen for endpoint, model and API key.
- The main chat composer invokes `ConversationEngine` on a single background executor, displays the returned answer and keeps a bounded in-memory conversation history.
- The user can cancel an in-flight request; the screen cancels work when the activity is destroyed.
- Provider error messages avoid echoing raw response bodies, request URLs or authorization headers.

## Deliberate limitations

- No streaming transport yet; the full answer is currently delivered as one callback after the provider response completes.
- Conversation history is in-memory only and is lost when the activity/process is recreated.
- No tool-call serialization or execution.
- No provider failover/router or provider connection test screen.
- No live provider request or Android device test has been run.
- API key is decrypted into app memory for the duration of provider configuration/request; Java strings cannot be reliably zeroed.

## Security constraints

- Production remote endpoints must use HTTPS.
- Local HTTP is restricted to `localhost` and `127.0.0.1`.
- Redirects are disabled to avoid forwarding authorization headers to another host.
- Do not log provider keys, authorization headers, raw error bodies or full request payloads.
- Provider settings do not send a request until the user explicitly presses Send in the chat.

## Next implementation step

Run CI and device verification, then add true streaming transport and durable conversation history as separate tested increments. Do not add tool execution until the explicit-approval and audit path is integrated.
