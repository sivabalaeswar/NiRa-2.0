package ai.nira.core.conversation;

import org.junit.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

public class ConversationEngineTest {
    @Test public void buildsSystemHistoryAndCurrentUserTurn() throws Exception {
        ConversationEngine engine = new ConversationEngine();
        List<ChatTurn> history = Arrays.asList(
                new ChatTurn(ChatTurn.Role.SYSTEM, "old system prompt"),
                new ChatTurn(ChatTurn.Role.USER, "Hello"),
                new ChatTurn(ChatTurn.Role.ASSISTANT, "Vanakkam"));
        final ChatRequest[] captured = new ChatRequest[1];
        ChatProvider provider = (request, listener, cancellation) -> {
            captured[0] = request;
            listener.onTextDelta("Hi");
            return new ChatResult("Hi there", "fake", "test-model");
        };
        final StringBuilder streamed = new StringBuilder();
        ChatResult result = engine.respond("You are NiRa", history, "How are you?",
                provider, streamed::append, new CancellationSignal());

        assertEquals("Hi there", result.getContent());
        assertEquals("fake", result.getProvider());
        assertEquals("Hi", streamed.toString());
        List<ChatTurn> turns = captured[0].getTurns();
        assertEquals(4, turns.size());
        assertEquals("You are NiRa", turns.get(0).getContent());
        assertEquals(ChatTurn.Role.SYSTEM, turns.get(0).getRole());
        assertEquals("Hello", turns.get(1).getContent());
        assertEquals("Vanakkam", turns.get(2).getContent());
        assertEquals("How are you?", turns.get(3).getContent());
        assertEquals(ChatTurn.Role.USER, turns.get(3).getRole());
    }

    @Test public void doesNotCallProviderWhenAlreadyCancelled() {
        ConversationEngine engine = new ConversationEngine();
        CancellationSignal signal = new CancellationSignal();
        signal.cancel();
        final boolean[] called = {false};
        try {
            engine.respond("", new ArrayList<>(), "Hello",
                    (request, listener, cancellation) -> {
                        called[0] = true;
                        return new ChatResult("unexpected", "fake", "fake");
                    }, StreamListener.NONE, signal);
            fail("Expected cancellation");
        } catch (ConversationCancelledException expected) {
            assertFalse(called[0]);
        } catch (ProviderException unexpected) {
            fail(unexpected.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsBlankUserMessage() throws Exception {
        new ConversationEngine().respond("", null, "  ",
                (request, listener, cancellation) -> new ChatResult("x", "", ""),
                StreamListener.NONE, new CancellationSignal());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void requestTurnsAreImmutable() {
        ChatRequest request = new ChatRequest(Arrays.asList(
                new ChatTurn(ChatTurn.Role.USER, "hello")));
        request.getTurns().add(new ChatTurn(ChatTurn.Role.ASSISTANT, "no"));
    }
}
