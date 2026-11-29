package net.fab3F.bot.commands.music;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.fab3F.bot.commandTypes.ServerMusicCommand;
import net.fab3F.bot.music.MusicHandler;
import net.fab3F.bot.music.VoiceHelper;
import net.fab3F.bot.perm.PermissionGroup;
import org.jspecify.annotations.NonNull;

import java.util.List;


public class PlayMusicCmd extends ServerMusicCommand {
    public PlayMusicCmd(MusicHandler musicHandler) {
        super(musicHandler);
    }

    @Override
    public boolean performServerCommand(@NonNull SlashCommandInteractionEvent e, @NonNull OptionContext optionContext, @NonNull Guild guild, @NonNull Member member) {
        // Join VC
        if (!VoiceHelper.joinHelper(member, guild.getSelfMember(), e.getJDA(), true)) {
            return false;
        }

        final String identifier = optionContext.getRequired("title").getAsString();

        return musicHandler.addContent(identifier, e, false);
    }

    @Override
    public @NonNull PermissionGroup getUserPermission() {
        return PermissionGroup.VOICE_NORMAL;
    }

    @Override
    public String getFurtherUsage() {
        return getFurtherUsageStatic;
    }
    public static String getFurtherUsageStatic = """
        Um diesen Befehl auszuführen, musst du dich im selben Sprachkanal wie der Bot befinden, falls der Bot bereits in einem Sprachkanal ist.
        Es können YouTube-Links, Spotify-Links sowie beliebige Suchbegriffe verwendet werden.
        Der Bot muss Zugriff auf den Sprachkanal haben.""";

    @Override
    public @NonNull String getDescription() {
        return "Spiele einen Song oder eine Playlist ab";
    }

    @Override
    public @NonNull List<Option> getOptions() {
        return List.of(new Option(OptionType.STRING, "title", "Der Name oder die URL des Songs oder eine Spotify/YouTube Playlist", true));
    }

}
