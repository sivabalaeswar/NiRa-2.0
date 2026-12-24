package ai.nira.core.conversation;

/**
 * Adapter boundary for cloud or local language models.
 * Provider implementations own networking, credentials, protocol parsing and timeouts.
 */
public interface ChatProvider {
    ChatResult generate(ChatRequest request, StreamListener listener,
                        CancellationSignal cancellation) throws ProviderException;
}
