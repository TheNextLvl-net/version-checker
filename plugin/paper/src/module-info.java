import org.jspecify.annotations.NullMarked;

@NullMarked
module net.thenextlvl.version.plugin {
    exports net.thenextlvl.version.plugin;

    requires static org.jspecify;
    requires static paper.api;
}
