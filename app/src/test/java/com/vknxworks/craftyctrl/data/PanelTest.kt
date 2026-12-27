package com.vknxworks.craftyctrl.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Users and roles are sent back as a whole: what Crafty didn't say is unknown, never "none". */
class PanelTest {
    private fun j(s: String) = Json.parseToJsonElement(s)

    @Test fun `a role's servers, all or none`() {
        assertEquals(emptyList<RoleServer>(), RoleServer.all(j("""{"status":"ok","data":[]}""")))
        val two = RoleServer.all(j("""{"data":[{"server_id":"a1","permissions":"11000000"},{"server_id":2,"permissions":"00000000"}]}"""))!!
        assertEquals(listOf("a1", "2"), two.map { it.serverId })
        assertEquals("11000000", two[0].mask)
        for (no in listOf("[]", "{}", """{"status":"ok"}""", """{"data":null}""", """{"data":{}}""", """{"data":[{"server_id":"a1"}]}""",
            """{"data":[{"server_id":"a1","permissions":"11000000"},{"permissions":"1"}]}""", """{"data":[{"server_id":"a1","permissions":"1"},3]}""")) assertNull(no, RoleServer.all(j(no)))
    }

    @Test fun `a user's permissions, with every limit`() {
        val p = UserPermissions.from(j("""{"data":{"permissions":"010","counters":{},"limits":{"SERVER_CREATION":0,"USER_CONFIG":5,"ROLES_CONFIG":-1}}}"""))!!
        assertEquals(setOf(CraftyPermission.USER_CONFIG), p.enabled)
        assertEquals(listOf(0, 5, -1), CraftyPermission.entries.map { p.limits[it] })
        for (no in listOf("{}", """{"status":"ok"}""", """{"data":{"permissions":"010"}}""", """{"data":{"permissions":"","limits":{"SERVER_CREATION":0,"USER_CONFIG":5,"ROLES_CONFIG":-1}}}""",
            """{"data":{"permissions":"010","limits":{"SERVER_CREATION":0,"USER_CONFIG":5}}}""")) assertNull(no, UserPermissions.from(j(no)))
    }

    @Test fun `a user with every role`() {
        fun user(roles: String) = PanelUser.whole(j("""{"user_id":3,"username":"alice"$roles}""").jsonObject)
        assertEquals(setOf("1", "4"), user(""","roles":[{"role_id":1,"role_name":"x"},{"role_id":4}]""")!!.roles)
        assertEquals(setOf("1", "4"), user(""","roles":[1,"4"]""")!!.roles)
        assertTrue(user(""","roles":[]""")!!.roles.isEmpty())
        for (no in listOf("", ""","roles":null""", ""","roles":{"1":{}}""", ""","roles":[{"role_name":"x"}]""", ""","roles":[1,null]""", ""","roles":["x"]""")) assertNull(no, user(no))
    }
}
