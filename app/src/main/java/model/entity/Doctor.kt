package model.entity

import java.io.Serializable

class Doctor : Entity, Serializable
{
    companion object
    {
        private const val serialVersionUID: Long = 1L
    }

    //---------------attributs---------------
    override var id: Int? = null
    var lastName: String? = null
    var firstName: String? = null
    var specialtyId: Int? = null

    //---------------constructeur---------------

    // Constructeur defaut
    constructor() {
        this.id = null
        this.lastName = ""
        this.firstName = ""
        this.specialtyId = null
    }

    // Constructeur init
    constructor(id: Int?, lastName: String?, firstName: String?, specialtyId: Int?) {
        this.id = id
        this.lastName = lastName
        this.firstName = firstName
        this.specialtyId = specialtyId
    }

    //---------------methode---------------

    override fun toString(): String {
        return "Doctor[id=$id, lastName=$lastName, firstName=$firstName, specialtyId=$specialtyId]"
    }
}