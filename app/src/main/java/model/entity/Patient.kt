package model.entity

import java.io.Serializable
import java.sql.Date

class Patient : Entity, Serializable
{
    companion object
    {
        private const val serialVersionUID: Long = 1L
    }

    //---------------attributs---------------
    override var id: Int? = null
    var lastName: String? = null
    var firstName: String? = null
    var birthDate: Date? = null

    //---------------constructeur---------------

    // Constructeur defaut
    constructor() {
        this.id = null
        this.lastName = ""
        this.firstName = ""
        this.birthDate = null
    }

    // Constructeur init (3 param pour DAO)
    constructor(id: Int?, lastName: String?, firstName: String?)
    {
        this.id = id
        this.lastName = lastName
        this.firstName = firstName
        this.birthDate = null
    }

    // Constructeur init complet
    constructor(id: Int?, lastName: String?, firstName: String?, birthDate: Date?)
    {
        this.id = id
        this.lastName = lastName
        this.firstName = firstName
        this.birthDate = birthDate
    }

    //---------------methode---------------

    override fun toString(): String
    {
        return "Patient[id=$id, lastName=$lastName, firstName=$firstName, birthDate=$birthDate]"
    }
}