package protocol.ProtocoleCAP

import ServeurGeneriqueTCP.Requete
import model.viewmodel.ConsultationSearchVM
import java.io.Serializable

class RequeteSEARCH_CONSULTATIONS : Requete, Serializable
{
    companion object
    {
        private const val serialVersionUID: Long = 1L
    }

    private val searchVM: ConsultationSearchVM

    constructor(vm: ConsultationSearchVM) {
        searchVM = vm
    }

    fun getSearchVM(): ConsultationSearchVM = searchVM
}