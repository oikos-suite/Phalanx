package org.phalanx.android.data.model

/** Where this account's latest message in a room stands while it has not reached the server. */
enum class OutgoingState {
    /** Queued with no connection: it leaves on its own once the server can be reached. */
    Waiting,

    /** On its way now. */
    Sending,

    /** The server refused it, or the queue stopped on it with the connection up: it needs the user. */
    Failed
}
