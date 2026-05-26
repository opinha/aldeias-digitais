package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AldeiasRepository(private val dao: AldeiasDao) {

    val allVillages: Flow<List<Village>> = dao.getAllVillages()
    val allMembers: Flow<List<Member>> = dao.getAllMembers()

    fun getMembersForVillage(villageId: Int): Flow<List<Member>> {
        return dao.getMembersByVillage(villageId)
    }

    fun getMemberById(memberId: Int): Flow<Member?> {
        return dao.getMemberById(memberId)
    }

    suspend fun insertVillage(village: Village): Long {
        return dao.insertVillage(village)
    }

    suspend fun insertMember(member: Member): Long {
        return dao.insertMember(member)
    }

    suspend fun populateInitialDataIfEmpty() {
        val villages = dao.getAllVillages().first()
        if (villages.isEmpty()) {
            val v1Id = dao.insertVillage(Village(name = "Aldeia Buridiná", description = "Comunidade tradicional com forte preservação linguística e cultural."))
            val v2Id = dao.insertVillage(Village(name = "Aldeia Inhumas", description = "Aldeia engajada no reflorestamento e agricultura familiar indígena."))
            val v3Id = dao.insertVillage(Village(name = "Aldeia Tekoa Anetã", description = "Território sagrado focado na educação de jovens líderes."))
            val v4Id = dao.insertVillage(Village(name = "Aldeia Maracanã", description = "Ponto histórico de encontro e representação pluriétnica urbana."))

            // Pre-populate member "Ixã" related to "Aldeia Buridiná"
            dao.insertMember(
                Member(
                    villageId = v1Id.toInt(),
                    ethnicName = "Ixã",
                    socialName = "Dante de Souza",
                    address = "Rua das Palmeiras, 123",
                    villageName = "Aldeia Buridiná",
                    photoUrl = "avatar_1"
                )
            )

            // Pre-populate additional members
            dao.insertMember(
                Member(
                    villageId = v1Id.toInt(),
                    ethnicName = "Tupã",
                    socialName = "Carlos Eduardo Rodrigues",
                    address = "Oca Central, Entrada Leste",
                    villageName = "Aldeia Buridiná",
                    photoUrl = "avatar_2"
                )
            )

            dao.insertMember(
                Member(
                    villageId = v2Id.toInt(),
                    ethnicName = "Ywyra",
                    socialName = "Mariana Silva Farias",
                    address = "Sítio Estrela do Norte, Km 12",
                    villageName = "Aldeia Inhumas",
                    photoUrl = "avatar_3"
                )
            )

            dao.insertMember(
                Member(
                    villageId = v3Id.toInt(),
                    ethnicName = "Arandua",
                    socialName = "Felipe dos Santos",
                    address = "Av. das Nações Indígenas, 45",
                    villageName = "Aldeia Tekoa Anetã",
                    photoUrl = "avatar_4"
                )
            )
        }
    }
}
