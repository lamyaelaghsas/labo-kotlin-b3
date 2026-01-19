package protocol.ProtocoleCAP

import ServeurGeneriqueTCP.Requete
import java.io.Serializable

class RequeteLOGIN : Requete, Serializable
{
    companion object
    {
        private const val serialVersionUID: Long = 1L
    }

    private var login: String
    private var password: String

    constructor(l: String, p: String) {
        login = l
        password = p
    }

    fun getLogin(): String {
        return login
    }

    fun getPassword(): String {
        return password
    }
}