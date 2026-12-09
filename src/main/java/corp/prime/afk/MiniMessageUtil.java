package corp.prime.afk;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;

final class MiniMessageUtil {
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private MiniMessageUtil() {}
    static Component render(String input) {
        return MINI_MESSAGE.deserialize(input == null ? "" : input);
    }
}
