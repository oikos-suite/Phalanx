package org.phalanx.android.data.model

/**
 * How much a room may notify, as the account's push rules say: the same on every device sharing
 * them. Bridges file a chat muted on its network as [Mentions], the only quiet mode they can set.
 */
enum class NotifyMode {
    /** The account's defaults: every message, or as the server's rules say for this kind of room. */
    All,

    /** Only mentions of the user and their keywords. */
    Mentions,

    /** Nothing at all, mentions included. */
    Muted
}
