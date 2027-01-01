package solitaire.engine.families

/** Les deux camps d'un théâtre : côté cour, ceux qui entourent le Roi ; côté scène, ceux qui s'en moquent. */
enum class Camp { Court, Stage }

enum class Family(
    val camp: Camp,
) {
    Wig(Camp.Court),
    Knight(Camp.Court),
    Actor(Camp.Stage),
    Puppet(Camp.Stage),
}

const val BABY = 1
const val CHILD = 2
const val TEEN = 3
const val PARENT = 4
const val GRANDPARENT = 5
const val ELDER = 6

/** Un membre d'une famille. Chacun est unique dans le jeu : il suffit à désigner sa carte. */
data class Member(
    val family: Family,
    val age: Int,
) {
    val id: Int get() = family.ordinal * ELDER + age - 1

    /** Peut-on poser cette carte sur [below] : un an de moins dans l'échelle des âges, et l'autre camp ? */
    fun follows(below: Member) = age == below.age - 1 && family.camp != below.family.camp

    companion object {
        val all: List<Member> = Family.entries.flatMap { family -> (BABY..ELDER).map { Member(family, it) } }

        fun of(id: Int): Member? = all.getOrNull(id)
    }
}
