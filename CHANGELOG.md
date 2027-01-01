# Changelog

Each version below becomes a GitHub release. To publish a new one: bump `versionCode` and
`versionName` in `app/build.gradle.kts`, add a matching `## [x.y.z]` section here, and push to `main`.

## [2.23.11] - 2027-01-01

Checked before this release was published, with Crafty's own program (4.10.2, 4.10.3 and 4.11.2) and a made-up server on a computer, and without a crash of CraftyCtrl. **On an Android emulator,** each time compared with what Crafty had afterwards: schedules made, changed, turned off and on, repaired, run at once, and deleted elsewhere while CraftyCtrl showed them; a sign-in that had ended; and the editor for a schedule, in six text sizes on its side and in three upright. **On a Samsung Galaxy S9,** with a copy shrunk like the released one: updated from 2.23.10 with the app lock on, where a wrong PIN was refused and the right one opened the app. Not tried: a Crafty that someone really uses, and a real fingerprint.

### Fixed
- **Schedules for a backup, restart, start or stop that you made or changed in CraftyCtrl never ran. Please look at your schedules, above all at the backups.** Crafty showed them, but CraftyCtrl had left out the command Crafty needs. New ones now run. One that lacks its command says "Doesn't run" and has a "Repair" button; nothing is changed until you confirm it.
- **Changing a schedule could delete it without a word,** in Crafty 4.10.3 and newer. CraftyCtrl now sends all of its values, reads the schedule back and only then says "Schedule saved". If Crafty deleted or changed it, the editor says so and keeps what you entered.
- "Every 3 days at 04:00" opens as what it is, no longer as "Daily at". What you don't touch in the editor stays as it was.
- Turning a task that runs after another task off and on no longer loses that other task. Crafty 4.10.3 to 4.10.5 themselves delete such a task when it is turned on; CraftyCtrl then makes it anew. It gets a new number: if a third task runs after that one, link it again in Crafty's web panel.
- "Run now" also works for a schedule that lacks its command.
- A schedule whose backup profile isn't there any more says so, and you can choose another profile.
- When someone else deleted a schedule in the meantime, CraftyCtrl says that it isn't in Crafty any more and loads the list again.
- On Crafty 4.11, a server without schedules no longer shows an error instead of an empty list.
- If the connection drops while the schedules load, CraftyCtrl says so instead of leaving some out. (Found and repaired by reading the code.)
- Repeats and cron lines that Crafty can't plan are refused with the reason.
- In the light theme, a switch that is on is easier to see: it has a darker colour.
- **A panel that fills almost the whole screen reacts to taps.** In two of the Ctrl apps, such a panel took no tap and didn't close with Back, with the phone on its side or with large text. CraftyCtrl has the same kind of panel; a narrow strip above it stays free now.

## [2.23.10] - 2026-12-31

Checked before this release was published, with a made-up Crafty panel on a computer, with builds shrunk like the released one that could reach nothing else, and without a crash of CraftyCtrl. **On a Samsung Galaxy S9:** updated from 2.23.9 with the app lock on, where a wrong PIN was refused and the right one opened the app; and the app lock turned off and on again. **On an Android emulator, with the phone on its side and the keyboard open, in English and in German with the largest text:** a word typed in the console's search, a command typed with the newest lines of the log above it, a word typed in the search of a log, a value typed in the server settings, a word typed in the editor for files, and the port of a new server; all of them could be read while typing. The editor, the server settings and the page for a new server were looked at upright too. In 2.23.9, what was typed on its side in the console's search, in the server settings, in the editor and on the page for a new server could not be seen there. For the pictures of those last three, a copy was used that allows pictures of those pages. **Not tried:** a real Crafty panel and a real finger.

### Fixed
- **With the phone on its side, you see what you type in the console.** With the keyboard open, the field for a command and the one for searching the console stood out of sight. Now the page's title and what else stood around the field make room while the keyboard is open.
- **With the phone on its side, you see what you type in the editor for files, in the server settings and on the page for a new server.** With the keyboard open there was no room left for the text at all.
- **While you type, those pages use all the room above the keyboard,** also upright: the keyboard's height was taken off twice, so that much of the page stayed empty.
- The search in a log has more room on a phone on its side: the title makes way while the keyboard is open.

## [2.23.9] - 2026-12-31

Checked before this release was published, with a made-up Crafty panel on a computer, with builds shrunk like the released one that could reach nothing else, and without a crash of CraftyCtrl. **On a Samsung Galaxy S9:** updated from 2.23.8 with the app lock on, where a wrong PIN was refused and the right one opened the app; and the app lock turned off and on again. **On an Android emulator:** a player's panel on its side, in English and in German with the largest text, to its last button, which was used on a made-up player; the word typed in that panel's lowest field, the reason, stayed in sight above the keyboard, upright and on its side, in both; a message for all servers typed with the keyboard open, with normal and with the largest text, on its side and upright, of one and of several lines, also when the phone was turned: the text stayed in sight, "Send" was reached and all five running servers got it; the lowest fields of the panels for schedules and backups, upright and on its side. In 2.23.8, "Send" could not be reached there on its side while the keyboard was open. Also there, changed, saved and read again after a new start: a server's options, its server.properties (72 settings), its backup settings, new schedules of each kind, of which one was changed and deleted again, and CraftyCtrl's own settings; players were put on and taken off the four lists of a stopped server, and a running one got them as commands; a new user, a new role and a new server were made, with their choices in what the panel received; in the panels for schedules and backups, a tap on the words turned the switches. **Not tried:** a real Crafty panel, a real finger, and signing in while the app lock is being turned off.

### Fixed
- **With the phone on its side, everything in a player's panel can be reached.** It didn't scroll, so kicking, banning and the rest at its end stood below the screen.
- **While you type in a question, the field stays in sight and the buttons come right after it.** Before, they were behind the keyboard, such as "Send" for a message to all servers, with large text and with the phone on its side.
- In German, French and Dutch, the button in a player's panel to kill the player has its own word. It had the one for stopping a server by force.
- A sign-in that is saved in the very moment the app lock is being turned off can't be lost with the lock any more. (Found by reading the code.)
- On the page "Players & bans", a screen reader says what the button at the bottom does: "Add" or "Ban a player". It had no name.
- In the panels for schedules and backups, a tap on the words beside a switch turns it on or off too.
- With large text, the row in Settings that says that notifications are blocked can be read. Its button stands under the words now.

## [2.23.8] - 2026-12-30

Checked before this release was published, on a Samsung Galaxy S9, with test copies shrunk like the released one that could only reach a made-up Crafty panel on a computer, and without a crash of CraftyCtrl. The phone went from dark to light and back while a message for all servers was being typed, with the question for signing out open, with a list open, and halfway through a PIN: with 2.23.7 all four were gone, with this version they stayed. A console command was typed, survived the same change, and was sent once. Updated from 2.23.7 with the app lock on: a wrong PIN was refused and the right one opened the app. "Forgot PIN?" and the question after it could be read to the last letter and had whole buttons, in four languages, in normal and the largest text, upright and on its side. The status bar behind an open list followed the change between light and dark. The icon was looked at in the list of apps and on the home page, by day and by night, and in Android's themed icons. On an Android emulator, the question for a message to all servers was opened with normal, larger and the largest text, upright and on its side, also with the keyboard open. **Not tried:** a real Crafty panel, a real finger, and other home screens than the one of the test phone.

### Fixed
- **A change of the phone between light and dark no longer closes what you have open.** A question, an open list and what you were typing in a question stay, and so do the digits of a PIN you are halfway through. Before, the page started again: they were gone.
- With the phone on its side, or with large text, a question uses more of the screen and scrolls as a whole, "Forgot PIN?" too. Buttons that don't fit beside each other stand under each other.
- While a list is open at the bottom of the screen, the letters of the status bar follow a change between light and dark.
- The app's icon no longer has a pale line along one edge at its top.

## [2.23.7] - 2026-12-28

Checked before this release was published, with test builds shrunk like the released ones that could only reach a made-up Crafty panel on a computer, and without a crash. **On an Android emulator:** when the panel's answer had no roles or permissions for a user, or no permissions for a role's servers, CraftyCtrl said so on the page and "Save" sent only the other fields (2.23.6 took all roles and permissions away from that user, and sent the role's servers with no rights at all); when the panel refused, the reason was shown on the open page and what was changed stayed: for a user, a role, a schedule, a backup profile, restoring a backup (with a long list scrolled to its top), and cloning and deleting a server; with 2.23.6 nothing of the refusal could be seen on the sheets, and behind the two questions it was hardly readable; tried again without the refusal, the user, role, schedule and backup profile were saved; and in German with the largest text, upright and on its side. **Questions and turning the phone:** with a server's name half typed under "Delete server", and with a backup picked and "RESTORE" half typed, turning the phone and turning it back kept the question and what was in it; 2.23.6 closed both questions when the phone was turned; with the largest text and the phone on its side, the questions for deleting and cloning a server could be read to their end in German, French and Dutch, and with the keyboard open the field for the server's name stayed in sight; the pages of a server were turned to their side and back, and a role's sheet kept the name typed in it; the question behind "Forgot PIN?" was opened in German and French on its side and cancelled, nothing was erased. **Updating** from 2.23.6 with the lock on, the PIN page on its side, Cancel and Back while the PIN was being saved, and a made-up finger, which could only be turned on with the PIN and then opened the app; the first page in Dutch, German and French, with large text and in the light theme. **On a Samsung Galaxy S9:** updating from 2.23.6 with the lock on kept the sign-in, a wrong PIN was refused, the lock was turned off and on again, and the app was opened again after each step; a user without roles in the answer was saved without sending roles, a refused user was saved at the second try, and a refused schedule, clone and deletion said so where you are; with CraftyCtrl ended by Android while the file page was open, the settings file was written whole, and with settings that can't be read no empty file was left and an earlier file kept its contents; a server's pages with the largest text; the question for deleting a server on its side, in German and French; and turning the phone with a server's name or "RESTORE" half typed kept both. **Not tried:** a real Crafty panel, and a real finger. **Not tried again:** erasing everything after "Forgot PIN?", files and uploads; nothing in them changed.

### Fixed
- **When Crafty refuses a change to a user, a role, a schedule or a backup, the reason is shown where you are.** Before, it appeared behind the open sheet and couldn't be seen. The same for restoring a backup, and for cloning or deleting a server.
- **Saving a user or a role no longer takes away what Crafty didn't say.** When Crafty's answer had no roles, permissions or servers in it, CraftyCtrl took that for "none", and "Save" sent that back. Now they are left as they are, and the page says so. Found by reading the code, then seen with 2.23.6 and a made-up panel.
- With large text and the phone on its side, the words of a question can be scrolled. Before, their end was cut off.
- Turning the phone no longer closes an open question or sheet, and what you typed or picked in it stays.
- A settings file that couldn't be written to its end is deleted, not left half.
- When your settings can't be read, they can't be exported or imported either. The page that says so already came first. Found by reading the code.
- When Android closed CraftyCtrl while you chose a file to export to, and your settings can't be read after that, no empty file is left behind.

## [2.23.6] - 2026-12-26

Checked before this release was published, on a Samsung Galaxy S9 with test builds shrunk like the released ones, a made-up panel on a computer and a made-up API key; no crash was logged, and no real panel was asked anything. **A page that isn't Crafty's:** with a "sign in first" (401) from something in between, the first page and the server alerts said that the answer isn't from Crafty, a download left no file, and the login stayed; with the panel back, alerts and downloads went on by themselves. **When Crafty refuses the sign-in** (403), one notification came, the checks went on, and the first page offered "Sign in again"; a wrong key there and then "Later" kept the old login, a good check took the notification away, and a new refusal was said again. Crafty's own 401 still signs you out, with one notification. **Uploads:** 12 MB in three pieces to a panel that took 50 seconds to put them together arrived whole and was called uploaded; 2.23.5 had stopped waiting before a panel was done after 40 seconds. **Schedules:** with a panel that says 403 for every number, the page said that there are no scheduled tasks, and a schedule that was there was found. **App lock:** updating from 2.23.5 with the lock on kept the sign-in; a wrong PIN; turning the lock off and on again, also with Cancel and Back tapped while it was being saved; and the PIN page with the phone on its side, in Dutch and German with large text. Digits typed before turning the phone have to be typed again. **Looks:** the first page, the server's pages and the settings in the light theme and with large and the largest text, and the first page in Dutch, German and French. **On an Android emulator:** the update and the lock again, and a made-up finger: turning it on asked for the PIN first, the finger opened the app, a wrong one didn't, and a finger that came after the PIN had been asked again turned nothing on. It opened in 0.46 seconds, no slower than before (three starts). **Only read in the code, not tried:** the secure storage not answering, and that long titles in the settings aren't cut off any more, which was changed after these tests. **Not tried:** a real panel, a real finger, "Forgot PIN?", and settings that can't be read.

### Changed
- **Turning on fingerprint unlock asks for your PIN first.** That way nobody can add their own finger while the app happens to be open. If it is on already, nothing changes.

### Fixed
- **Your login is no longer deleted because of a page that isn't Crafty's.** When a proxy or VPN in between answered with its own "sign in first" (401), CraftyCtrl signed you out and deleted the saved login, and server alerts stopped. Now only Crafty's own refusal does that. Anything else says "Got a response that isn't from Crafty", and your login and the alerts stay.
- **When Crafty refuses the sign-in, CraftyCtrl now says so.** Crafty answers an expired login or a removed key with "access denied" (403). Server alerts then stayed silent without a word. Now you get one notification, the checks go on, and the first page offers to sign in again. Your saved login stays until another one works.
- **A very large upload no longer fails at the end.** Crafty puts the file together after the last piece and only answers then. CraftyCtrl waited 30 seconds for that; now it waits up to ten minutes.
- **A server without schedules shows an empty list** with versions of Crafty that can't list them and say "not authorized" about a schedule that isn't there. Before, it said that this version can't list schedules.
- When the phone's secure storage doesn't answer for a moment while you turn the lock off, the lock stays on. Before, a sign-in could be left behind that could never be opened again. This was found by reading the code, never seen.
- Turning the lock off is refused when the app locks at that same moment.
- Back and Cancel no longer leave a PIN page while your PIN is being checked or saved. The page says "Saving…" meanwhile.
- The PIN keys no longer move when a longer message comes or goes.
- The message when "Forgot PIN?" couldn't delete everything is short enough to be read whole.
- After a wrong PIN, some of the keys you had pressed lost their background.
- With large text, long texts in the settings are no longer cut off with dots.

## [2.23.5] - 2026-12-26

Checked before this release was published, on a Samsung Galaxy S9 with test builds shrunk like the released ones, a made-up panel on a computer and a made-up API key; no crash was logged, and no real panel was asked anything. **Downloads:** a file fetched from the panel was the same as on the panel. The same file on the phone was then picked again while the panel answered with an error, answered with a web page, broke off halfway, or the download was cancelled halfway: the file on the phone stayed as it was each time, and a good download replaced it. With 2.23.4 the same file was gone after the panel's error. **Backups:** a backup from the Backups page was saved as a new file and over an existing one, the same as on the panel; when a web page came back instead, CraftyCtrl said so, the existing file stayed and no new one was left. **Uploads:** one of 1 MB and one of 25 MB in six pieces arrived whole, the second with a panel that took eight seconds to put the pieces together. A web page in the middle, and a last piece that the panel didn't count as complete, were said and not called uploaded; without an answer to the last piece CraftyCtrl said that it isn't known, and sent it once. **While you pick a file:** Android ended CraftyCtrl behind its file page during a download and while the settings were saved, with and without the app lock, and during an upload without it. It came back on the same page, said that the download or upload has to be started again, left no empty file behind and kept an existing one; the settings file was written. **Idle connections:** four commands were sent to a panel that closes a connection after one second, each three seconds after the last request. 2.23.5 sent all four once; with 2.23.4 two of the four never arrived. A restart, a stop and a small upload, each after the same pause, also arrived once. Also tried: updating from 2.23.4 with the app lock on and a panel signed in, and turning the lock on and off with a restart after each; and the pages of a server, with a backup profile and a schedule, and the account page. A command that the panel took without an answer was sent once, and CraftyCtrl said that it isn't known. **On an Android emulator:** the downloads of a backup, the uploads and the commands again, and the first page in Dutch, German and French, the server page with large text and in the light theme. **Only in automatic tests:** not enough space or a full storage. **Not tried:** a real panel and the fingerprint.

### Fixed
- **A download that fails no longer costs you an earlier backup.** If you picked an existing file to replace, CraftyCtrl emptied or deleted it when the panel didn't answer, when another download was still running, or when the connection broke. It now asks the panel first. When the file you picked already holds something, everything is fetched into the app before that file is touched. That needs the space twice for a moment; if there isn't enough, CraftyCtrl says so and your file stays as it was.
- **CraftyCtrl comes back on the page you were on when Android ended it while you picked a file.** Before, it started on its first page, and the settings file you were saving stayed empty without a word. A download or upload can't go on after that: CraftyCtrl now says so, and leaves no empty file behind.
- **A start, a stop or a command no longer fails because the panel closed an idle connection.** Many servers close a connection after a few seconds without a request. The next change could then be sent on it and never arrive, and CraftyCtrl showed an error although the panel was there. Since 2.23.3 it wasn't tried again either, because a change must never be sent twice. Every change now gets a new connection, and still goes out once.
- A sign-in page or something else that isn't the backup is no longer saved as one.
- **An upload only counts when Crafty says that it has the file.** A web page that came back instead of Crafty's answer, such as a sign-in page, counted as uploaded. When no answer comes to the last part, CraftyCtrl now says that it isn't known whether the file is there, instead of "Network error".
- When the phone's storage is full during a download, CraftyCtrl says so instead of blaming the connection.
- A download or a settings file saved over a longer one no longer keeps the end of the old file.

## [2.23.4] - 2026-12-25

Checked before this release was published, on a Samsung Galaxy S9 with test builds shrunk like the released ones, a made-up panel on a computer and a made-up API key; no crash was logged, and no real panel was asked anything. When the panel sent a console command on to another address, 2.23.3 cleared the box as if it had been carried out; this version says "Not carried out" and keeps the text, and the same command sent again arrived. Also tried: updating from 2.23.3 with the app lock on and a panel signed in; turning the lock off and on again; signing out with the lock on, closing CraftyCtrl and signing in again; a damaged sign-in, where the second copy was used; both copies damaged, which was said, and "Try again" once they were whole; and "Forgot PIN?" to the end. **Only in automatic tests:** other changes that are sent on, a full storage, a lock that can't be turned off or reset because nothing can be saved, and a damaged lock file. **Not tried:** "Start over", the notification that server alerts wait, a file uploaded to a panel that sends it on, and a real fingerprint.

### Fixed
- **A sign-in or settings that can't be read are no longer taken for empty.** CraftyCtrl keeps a second copy of your sign-in, your settings, the certificates you confirmed, the panels you accepted without encryption and the push registration. If both can't be read, it says so instead of showing an empty sign-in form, and lets you try again or start over. Until then CraftyCtrl hides itself in screenshots and recent apps, and nothing is written over the damaged file. Server alerts wait, and a notification says so.
- **A damaged lock file no longer turns the app lock off.** CraftyCtrl keeps a second copy, and your PIN is checked with that. If both can't be read, the app stays locked.
- **Signing in with the app lock on works again after a restart.** When you were signed out and the app had locked, signing in ended with "Unlock CraftyCtrl first", and there was no way to unlock. The lock now asks for your PIN first.
- **A change that the panel sends on to another address is no longer taken for done.** A deletion, a start, stop or restart, a command or an uploaded file was then answered with "ok" although nothing had happened. CraftyCtrl now says that it wasn't carried out.
- Signing out, and removing another panel, only count when the login is gone from the phone. When that fails, for example because the storage is full, CraftyCtrl says so; until now the login came back at the next start.
- Turning the app lock off only counts once that is saved. When it can't be, the lock stays on, your PIN keeps working and CraftyCtrl says so.

## [2.23.3] - 2026-12-25

Checked before this release was published, on a Samsung Galaxy S9 with test builds shrunk like the released ones, a made-up server and made-up player names; no real panel was asked anything. Signing in over HTTPS to a stand-in panel worked: the page to check its certificate, the server list, a restart, and the message when the panel is gone. While the key didn't answer, 2.23.2 saved the last check with the player's name unencrypted. After the update it is encrypted, also with the app closed by force at each of the four steps of moving the key. With a key that didn't answer, nothing was written, and the check was saved encrypted once the key was back. With a lost key a new one was made and used after a restart too. When the panel carried something out but the connection ended before the answer, 2.23.2 sent a console command three times and a restart twice; this version sent the command, the restart and a saved file once each, said that it isn't known whether it was carried out, and kept the text that was typed. The save, done again by hand, then worked. Also tried: the live console, also after the connection broke and with the app in the background; a file of 9.5 MB sent and fetched whole, and cut off halfway; editing and saving a file; and a server that has gone from the panel. Not tried on the phone: a panel with several addresses. The test phone has no separate security chip, so the faults were imitated.

### Fixed
- **A command, a start or a stop goes to the panel once.** When the connection broke before the answer came, it could be sent again by itself, seen up to three times. CraftyCtrl now says that it doesn't know whether it was carried out, so you can look first.
- **A panel with several addresses is found when some of them lead nowhere,** for example over a VPN that offers IPv6 without a way out. CraftyCtrl tried them one after the other until the time was up; it now tries them side by side, also when it reads the panel's certificate.
- When the time for a request runs out, CraftyCtrl says that Crafty took too long, not just "timeout".
- **A save that can't be put in its place no longer removes the copy that was there.**

### Security
- **What CraftyCtrl remembers of the last server check (with player names) is never saved unencrypted any more.** While the phone's secure storage didn't give the key, for example after a phone update, it was saved unencrypted in CraftyCtrl's own folder on the phone, where other apps can't read. Your logins aren't part of this; they have a key of their own. What is still there is encrypted at the next check of that server. When there is no key now, it waits in memory until it can be encrypted. If the phone lost the key for good, CraftyCtrl makes a new one and the next check starts fresh.
- That key moves by itself out of the phone's separate security chip, one step per start.

## [2.23.2] - 2026-12-24

Checked before this release was published, with test builds on a Samsung Galaxy S9, a stand-in panel with two made-up servers and a made-up failure of the secure key. With a build made like this release: updating from 2.23.1 with the lock on keeps the PIN and the sign-in, wrong PINs are refused and lead to a wait, and the PIN can be changed. With every old key failing: typing the PIN anyway, a new PIN after the fingerprint, the reset with the phone's screen lock when the fingerprint doesn't work either, and signing in again. Seen just before the last small changes and not repeated after them: the reset ended while the new PIN was being saved, putting off signing in with "Later", and most of the new pages in one of four languages each, light or dark, some with the phone on its side. Not tried: a real panel, several panels at once, and server alerts. **Nothing of this was seen on a phone with a separate security chip (StrongBox), with a real fingerprint or with a real screen lock:** the S9 has no such chip and neither of the two set up, so a stand-in answered for them. The same repair, as released in MemoCtrl 0.16.1, did bring one phone with this fault back in.

### Fixed
- **"Wrong PIN" for the right PIN after a phone update.** The PIN is checked with a key in the phone's secure hardware, and after a system update some phones can't use that key any more. CraftyCtrl now asks the hardware itself. If the key is lost, the lock screen says so, your fingerprint opens it, and you choose a PIN again. Without a fingerprint, the phone's screen lock lets you reset the lock and keep your panels, alerts and settings. If the secure storage only didn't answer, it says that instead, and it doesn't count as a wrong try.
- **When the saved sign-in can't be opened any more, your panels and settings stay in sight.** CraftyCtrl asks you to sign in again, with the address filled in, and "Later" leaves that for another time. Before, the panel was signed out. Without a sign-in nothing is asked of the panel.
- After a fingerprint was added on the phone, fingerprint unlock turns itself off once the PIN has opened the app, instead of saying so at every lock. Turn it on again in Settings.
- With the phone on its side, the PIN digits are next to the dots instead of below the edge of the screen.

### Security
- New keys for the PIN and the sign-in are no longer made in the separate security chip but in the phone's ordinary secure hardware, and a key that still works moves over by itself. This gives up some protection against someone who takes the phone apart, for keys that survive a phone update.
- The PIN's key is only replaced after the new copy was read back and opened, and nothing is deleted before that.

## [2.23.1] - 2026-12-23

Checked before this release was published, with test builds on a Samsung Galaxy S9 without a screen lock, against a stand-in panel with made-up servers: updating from 2.23.0 with the app lock on keeps the sign-in and the servers; a restart with a warning counts down, goes on counting after you leave the app and come back, and can be cancelled; both tabs, a server's page, and setting a PIN and unlocking with it. Not tried: the fingerprint prompt, because that phone has no screen lock, and the new Dutch word on a phone.

### Fixed
- **The countdown before a stop or restart** only redraws while it's on screen. The countdown itself goes on as before.
- **Dutch:** a shorter word for compressed backups, so that it no longer breaks in the middle at large text sizes.

### Behind the scenes
- Newer AndroidX libraries (core, navigation, fragment, biometric).

## [2.23.0] - 2026-12-23

Checked before this release was published: debug builds on a Samsung Galaxy S9 without a screen lock, against a stand-in panel with made-up servers. Updating from 2.22.2 with the app lock on kept the sign-in and the servers. A reset asked twice; closed right after confirming, no file of CraftyCtrl was left and the lock was off. After that only layouts changed: the buttons of a server and its backups were looked at in English, German, French and Dutch, at normal and the largest text size. Not tried: confirming with a phone's screen lock, and giving up a real push address.

### Added
- **Tap the tab you're on to go back to the top**: Servers and Host on the main page, and Overview, Stats, Files, Backups and Schedules on a server's page. On Console it jumps to the newest line and follows the log again. The side rail in landscape does the same.

### Changed
- **"Forgot PIN?" erases everything CraftyCtrl keeps on the phone:** the panel's address and your sign-in, confirmed certificates, server alerts, the push address and settings. Until now the push address and settings stayed behind. The page lists what goes and asks twice. The reset is written down first, and one that was cut off is finished at the next start. With push on, the push address is also given up at ntfy.
- **The blur behind the tab bar** is the app's own code now, drawn only when what's behind it changes, instead of a library's. It looks the same.
- **The glowing ring on Servers and Overview** no longer needs a blur in every frame, and stays round in landscape.
- **"New server" moved to the top of the Servers tab**, next to Broadcast. As a floating button it covered the RUNNING/STOPPED status of the servers that happened to be under it.
- **German:** "Speicher" was used for both memory and storage. Memory is now "Arbeitsspeicher" and storage "Speicherplatz" everywhere.
- **A new panel on plain HTTP outside your own network is refused.** CraftyCtrl connects without encryption only to an address on your own network or tailnet, so your password never crosses the internet unencrypted. A panel you signed in to earlier keeps working.

### Fixed
- **Landscape and tablets:** the tabs are a rail at the side and nothing floats over the content; the rail's labels keep a margin.
- **Very large text:** Restart, Stop and Kill stand below each other, so their words are whole. In the server list the port moves to the second line instead of being cut to ":255…". At that size the totals beside memory and storage, long folder paths and some long rows are still cut with "…", and a long label on a backup can break in the middle.
- **German and French at normal text size:** each button gets room for its longest word, and a name of two words uses two lines.
- **Long values on the Host and Stats cards** wrap or end in "…" instead of being cut off.

### Security and privacy
- **The keyboard is asked not to learn** from what you type in CraftyCtrl (addresses, names, console commands).
- **Releases are signed with APK Signature Scheme v3** as well as v2 (same key, so it installs as a normal update), and every build now checks the app's permission list, its libraries against known vulnerabilities, and that the app writes nothing to the system log.

### How it's made
- **Unit tests, run before every build:** the rule for when a stopped server alerts (two checks in a row, never for a restart), the push message format, size formats and the own-network address check. A release isn't built when one fails.
- The build workflow only runs when the app itself changes, and a newer push replaces a build that is still running.

## [2.22.2] - 2026-12-16

Checked on a spare test phone with a debug build against a test panel before this release was published: signing in with an API key and a self-signed certificate, the server list, a server's page, the host page, the app being closed by Android in the background, large text and display size, landscape, light theme and every language.

### Changed
- **Large text and display size:** both tabs in the tab bar keep their full size, and the selected tab shows its name only when it fits whole (otherwise just its icon).
- **Landscape:** screens keep clear of side navigation buttons and the camera cutout on phones that have them at the side.
- **The host page's error message** ("host stats unavailable") scrolls when large text doesn't fit it above the tab bar.
- **Another app's autofill** (a password manager) no longer offers to save an API key, a server secret (like an RCON password) or another user's password as your login. Your panel sign-in can still be saved and filled.

## [2.22.1] - 2026-12-15

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **The floating tab bar sits lower.** It is now 12 dp above the navigation bar instead of 28 dp, so it sits closer to the bottom edge and covers less of the screen. Everything that floats above it (buttons and pop-up messages) and the room left at the end of lists move down with it, so the gaps stay the same.

### Documentation
- README: the Ctrl series table now lists AuthCtrl, the new offline two-factor authenticator (TOTP, HOTP, Steam, Yandex and mOTP codes in an encrypted vault, with Aegis-compatible backups). Docs only; the app itself is unchanged.
- README: the Ctrl series table now lists DiagCtrl, the new offline phone test and report app. Docs only; the app itself is unchanged.

## [2.22.0] - 2026-12-04

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **A hidden easter egg.** Tap a server's name 7 times for a Creeper surprise, and restarting a server shows "Ssss… 💥".

### Changed
- **System fonts only.** The app no longer bundles its own fonts: numbers, IDs and other fixed-width text now use your phone's built-in monospace font, and everything else uses the system font as before. The app is a little smaller too.

## [2.21.0] - 2026-12-04

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **New look: Ctrl Tonal.** The background glows are gone. Every screen is built from deep, dark tones in one colour family (soft light ones in light mode), with cards as solid rounded blocks one tone above the background instead of glass.
- **Colours follow your wallpaper.** With "Colour from wallpaper" on (the default), the background, cards, text tones and accent all come from your wallpaper. Turn it off in Settings and the same tones are worked out from the app's own colour instead.
- **Buttons and the selected tab** use the accent: main buttons are filled with it, and the selected tab sits on a soft pill of a deeper accent tone instead of a white (or black) pill.
- **Tab bar**: the frosted tab bar is more see-through, in the new bar tone. "Reduce transparency" in Settings makes it solid.
- **Switches** are one solid accent colour when on (no more two-colour gradient).

## [2.20.0] - 2026-12-03

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **New look: Ctrl Island.** Cards and settings lists now sit in frosted-glass islands with rounded corners and a thin edge, over a true-black (or light) background with soft glows in two colours. Text inside cards keeps clear of the edges.
- **New app icon.** A drawn grass block on a tile that follows your phone's theme: light in light mode, dark graphite in dark mode. With themed icons turned on, it takes your system colours like the other icons.
- **Reduce transparency** (Settings): turns the glass into solid panels and switches off the blur, if you find it easier to read or want to save a little battery.

### Changed
- **Colours from your wallpaper are now on by default.** The accent and the second glow colour come from your wallpaper (Material You). To keep the app's own green, turn off "Colour from wallpaper" in Settings; if you had turned it off before, it stays off.
- **Switches** run from the accent into the second colour when on, the knob is white and springs across, and the phone gives a light tick when you flip one.
- **Tab bar**: the frosted tab bar uses the new glass colours, and the selected tab is a soft tint of the accent instead of a solid white (or black) pill.

## [2.19.2] - 2026-12-03

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text and icons are readable again.** The previous version made screen backgrounds see-through to show the glow, and on those screens text and icons without their own colour, such as screen titles, list names and top-bar icons, fell back to black on the dark background. They use the theme's text colour again.
- **No more bright blocks in lists.** Every row drew its glow past its own edges, so the rows stacked their glow on top of each other and the top of a list showed a bright, hard-edged block of colour. Each row now draws only its own part of the glow, so the glow looks the same as on the rest of the screen.
- **Labels above the big number are no longer cut off.** The first and last letters of the small labels at the top of the main card (for example the label on the left and the sort order on the right) were clipped by the card's rounded corners, left over from when the card had a box.

## [2.19.1] - 2026-12-02

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The status bar is no longer black.** The app asked Android to paint the status bar (and the navigation bar) a solid colour, which your phone draws over the app. Both are now see-through, so the accent glow carries on behind the clock and icons, and the gesture bar sits over the app instead of a black strip.
- **The glow on every screen.** Screens, top bars, tab rows and the lock screen used to paint a plain background over the accent glow, so it only showed on some screens, or only behind the status bar. They now draw the same glow, lined up with the rest of the app, so it looks the same everywhere and nothing shows through when a list scrolls under a top bar.
- **A softer status bar over pictures.** The layer behind the clock is now slightly see-through (92%), so over a backdrop or artwork it reads as a soft shade rather than a solid band, while text that scrolls under it stays hidden.

## [2.19.0] - 2026-12-02

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **The Pulse ring on the main screen.** The server list's overview is now a glowing ring: players online, lit for the share of player slots in use, with the servers running and the panel's CPU under it (or the CPU load, when no server is set up).
- **The status bar follows the theme.** The strip behind the clock and icons now shows the app's soft accent glow over its background instead of plain black (or white), and lists scroll softly under it instead of stopping at a hard edge.

## [2.18.0] - 2026-12-02

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Your phone's own font.** All text now uses your phone's system font (Roboto, or the font your phone maker uses) instead of the bundled Instrument Sans, so the app matches the rest of your phone. Numbers and code keep JetBrains Mono. The app is a little smaller because it no longer carries its own font.
- **A floating tab bar.** The tab bar at the bottom is now a rounded pill only as wide as its tabs, centred, slightly see-through with a soft shadow and no outline. The selected tab is a round white pill (black in light mode) with its name; the others show just their icon.
- **A smaller tab title.** Each tab's title is now 24-point semibold instead of the big bold heading, and sits right under "CraftyCtrl", so lists start higher on the screen.
- **Icons in small tiles.** Icons in lists and settings sit in small rounded grey tiles, and grey icons are drawn in the text colour so they're easier to see.

## [2.17.1] - 2026-12-02

Built and checked by CI only: not yet run on a phone when it was published.

### Fixed

- **"Colour from wallpaper" now reaches every control.** With the switch on, standard controls such as loading spinners, text cursors and selections, sliders and date or time pickers also take your wallpaper's colour instead of staying in CraftyCtrl's own colour.

## [2.17.0] - 2026-12-02

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Colour from wallpaper.** A new switch in Settings, "Colour from wallpaper", lets CraftyCtrl use your wallpaper's colour (Material You) as its accent instead of its own, for the glow, switches, highlights and anything else in the accent colour. It's off by default; black, white and the rest of the look stay the same.

### Changed

- **No more boxes.** Lists, settings groups, cards and stat tiles no longer sit in grey boxes: everything is straight on the background, separated by spacing and thin lines, like AdCtrl.
- **The big card at the top is no longer a coloured box.** Its big number and text now sit straight on the background in white (black in light mode), with the accent kept for highlights.
- **A simpler header.** The top of each tab shows "CraftyCtrl" small and grey instead of the capitalised wordmark.
- **A server's page opens on a glowing ring.** The players online (or the CPU load when the player count isn't known) is now a big number inside a ring that fills to match, like the ring in AdCtrl. The CPU history bars are still under it.

## [2.16.0] - 2026-12-02

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **A new look: Pulse.** CraftyCtrl gets the calmer, more modern design that AdCtrl got first, replacing the violet "Signal" look. Dark mode is now pure black with deeper, borderless cards; light mode is a soft cool white. Dark or light still follows your phone.
- **A colour of its own.** CraftyCtrl's accent is now mint instead of violet, so each Ctrl app is easy to tell apart while they all share the same look.
- **The selected tab is a white pill** (black in light mode) in the tab bar, instead of a violet one.
- **Main buttons are white pills** (black in light mode) instead of violet rounded rectangles.
- **Rounder controls.** Switches, chips, small buttons and the profile picture are now fully round.
- **A new font.** Text uses Instrument Sans instead of Space Grotesk, and small labels use it too instead of a monospaced font, so the app reads more calmly. Section names are no longer in capitals.
- **Cards no longer have outlines**; they stand out from the background by their colour alone.

## [2.15.3] - 2026-11-22

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The progress notification no longer hangs when you leave the app.** After tapping Start, Stop or Backup and switching to another app (with server alerts off), Android pauses CraftyCtrl within seconds, so the "Starting…" or "Backing up 23 %" notification used to stay stuck in the shade, unremovable, for up to an hour, and the result never came. Now, as soon as CraftyCtrl leaves the screen while server alerts aren't running, the notification is no longer pinned: it keeps its title, says "Still working. Open CraftyCtrl to follow it." and can be swiped away. When you open CraftyCtrl again it carries on following the start, stop or backup as before and shows the result. With server alerts on (the alerts service keeps the app running) nothing changes.
- **A backup's progress no longer reconnects every 2 seconds when the live connection fails.** When Crafty's WebSocket can't be used (for example a reverse proxy without WebSocket support), the backup notification used to open a new connection every 2 seconds for up to an hour. It now waits longer after each failure (2, 4, 8… up to 60 seconds) and stops trying if Crafty refuses the login; the notification still ends on its own as before.
- **No stray first alert after adding a second panel.** When you added another panel, what the alert checks remembered about the first panel's servers (including player names) stayed on the phone, and the first check on the new panel could compare against a different server with the same number and raise a false "stopped" or "player joined" alert. Adding a panel now starts the alert checks fresh, as switching panels already did.
- **Smoother sign-in and panel changes.** Saving the login after signing in or adding a panel (encryption with the phone's secure key store) and removing a panel from the list now happen in the background instead of briefly freezing the screen.
- **Uploads, downloads and the settings file no longer block the screen on slow storage.** Reading a picked file's name and size before an upload, finishing a download, and saving or reading the settings file are now done in the background, which matters when the file is on a cloud drive or USB stick. A download whose last write to the storage fails now counts as failed (and leaves no half file) instead of "Downloaded".

### Security

- **"Forgot PIN?" now asks for the phone's own screen lock first.** Resetting the app lock signs you out and forgets the login, so it shouldn't be open to anyone who picks up your unlocked phone. After you confirm, CraftyCtrl asks for the phone's PIN, pattern, password or a fingerprint; only then is the lock reset. Cancelling leaves everything as it was. A phone without a screen lock keeps the old confirmation alone, as before.

## [2.15.2] - 2026-11-22

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Removed

- **Diagnostics is gone from the server menu.** The **⋮** menu on a server no longer has **Diagnostics**, the item that sent eight test requests to Crafty (stats, server, backups, history, panel stats, backup files and the file list) and showed the raw replies in a dialog with a Copy button. The code that made those requests and built the report is gone too. Nothing else in the menu or the app changes.
- **Log lines are stripped from the release build.** The release build already removed debug, verbose and info log lines; it now also removes warning, error and other log lines, so nothing CraftyCtrl or a library writes to Android's log ends up in the app you install. CraftyCtrl's own code doesn't log at all.

## [2.15.1] - 2026-11-21

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Game mode buttons and message in your language.** The Survival, Creative, Adventure and Spectator buttons on a player's sheet, and the "… is now in … mode" message after tapping one, used Minecraft's English command words. They now use the phone's language (for example "Überleben" in German, "Survie" in French). The command sent to the server is unchanged.
- **Mod and plugin messages in your language.** After turning a mod or plugin on or off, or adding one, the short message ("… enabled. Restart the server to apply.", "Added …. Restart the server to load it.") was always in English. It now uses the phone's language.
- **Player list names inside sentences read right.** "Remove … from the whitelist?" and "The … list hasn't loaded" put the list's title in lower case, which broke German nouns ("whitelist", "gebannte spieler") and lowered "IPs" to "ips" in every language. Each language now has its own wording for the list inside a sentence, such as "the banned IPs list", "die Liste der gebannten Spieler" or "la liste des joueurs bannis".

### Documentation

- **README Requirements corrected:** it still said Crafty's own self-signed certificate isn't accepted. Since 2.14.0 it is, once you confirm its fingerprint, as the Features list already said.

## [2.15.0] - 2026-11-21

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **CraftyCtrl in French and German, following the phone's language.** With the phone set to French or German, every screen, message and notification of CraftyCtrl is now in that language (French with the polite "vous", German with the informal "du"); Dutch stays Dutch and any other language gets English. There is still no language switch in the app, but CraftyCtrl now tells Android which languages it has, so Android's per-app language setting (Settings > Apps > CraftyCtrl > Language) lists English, Dutch, French and German. As in Dutch, names from Minecraft and Crafty (whitelist, allowlist, server.properties keys, RESTORE, the webhook fields to copy into Crafty) stay as they are. The translation has not been read on a phone yet.

## [2.14.0] - 2026-11-21

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Live stats over Crafty's WebSocket.** The server page and the server list now get their numbers pushed by Crafty the moment they change, over the same WebSocket its web panel uses: a server's status, CPU, memory, players and world size on its page, and every server's status plus the host's CPU, memory and disks on the list and the Host tab. While that works, CraftyCtrl asks Crafty the old way only once every 15 seconds (the pushed messages don't say whether a server is still "waiting to start" or "updating", so a full answer is still fetched now and then). When the socket can't connect, everything is refreshed on the timer from Settings as before. The console already streamed live; it now shares one connection with the stats.
- **A progress notification for start, stop and backup.** When you start or stop a server or run a backup from the app, a notification stays in the shade while Crafty works on it and ends with how it went: "is running", "has stopped", "crashed", or the backup finished or failed (with Crafty's reason). A backup shows its percentage, which Crafty reports over the WebSocket; on a Crafty version that doesn't send it the bar just keeps moving. A start or stop is followed for up to 5 minutes and a backup for up to an hour; after that the notification says it is still going and to open the app. It needs the notification permission (the same one server alerts use) and has its own channel, "Start, stop and backup progress", that you can turn off in Android's settings. It only runs while the app's process is alive: if Android closes CraftyCtrl, the notification removes itself. While the app is locked it can't ask Crafty anything, so it waits until you unlock. On a locked phone it shows no server name.
- **The Backups tab shows a running backup's percentage** while the server page is open.
- **Self-signed certificates, confirmed by fingerprint.** A panel that uses the certificate Crafty makes for itself (no reverse proxy) used to be refused with "Android doesn't trust the panel's certificate". Signing in now reads that certificate without sending anything, shows who it was issued to, until when it is valid and its SHA-256 fingerprint, and connects only after you tap **Trust this certificate**. From then on exactly that certificate is accepted for that panel, for the app, the live console and downloads; any other certificate is refused, and if the panel later shows a different one you are told it changed and asked again when you sign in. The You page shows the confirmed fingerprint. Panels with a normal certificate work as before and are never asked. The confirmed fingerprints are forgotten with "Forgot PIN?" and when you remove the panel.
- **Several panels with a switcher.** The You page (tap your profile picture) has a new **Other panels** group: **Add a panel** opens the sign-in form for another Crafty panel, or for the same panel as another user, while you stay signed in to the one you had. Tap a panel in the list to switch to it; the button on its row removes it from this phone. Every panel's login is encrypted the same way as before (and with your PIN while the app lock is on). Server alerts, player alerts and push only watch the panel that is on screen; switching makes the next alert check start fresh. When you sign out of one panel, the sign-in screen lists the panels you are still signed in to.
- **Download files and backups to the phone.** In the file browser, the menu of a file has **Download to phone**, and a folder has **Download as zip** (Crafty zips it first). In a backup profile's **Restore** dialog, **Download the picked backup to this phone** saves that archive. Android's own "save as" screen asks where to put it, so CraftyCtrl still needs no storage permission. A line with the size so far and a Cancel button shows while it runs (Crafty doesn't say how big a download is, so there is no percentage); a download that fails or is cancelled leaves no half file behind. Needs a Crafty version whose API offers downloads (backups: 4.4 or newer); on an older one the app says so.
- **Users and roles.** New pages behind the profile picture, under **Manage the panel**. **Users**: see every user, add one (name, password, can sign in, superuser), change their roles and the three panel permissions (create servers, manage users, manage roles, each with an optional limit), set a new password, or delete them. **Roles**: add, rename or delete roles, require two-factor sign-in for a role, and pick per server what the role may do (commands, terminal, logs, schedules, backups, files, config, players). Saving asks for your fingerprint or screen lock first; deleting a user or a role asks you to type its name. Crafty decides what your account may do: without the right permission the page says so, and Crafty only tells a superuser which servers a role has (otherwise those are left as they are).
- **Audit log.** Also under **Manage the panel**: Crafty's own log of who did what, on which server and from which address, newest first, with a search box. Crafty only shows it to a superuser.
- **CraftyCtrl in Dutch.** The whole app is translated into Dutch (Belgian Dutch, informal). Android picks the language by itself: with the phone set to Nederlands the app is in Dutch, otherwise in English. There is no language switch in the app; on Android you can also choose a language per app in the phone's settings. Names from Minecraft and Crafty (whitelist, operators, server.properties keys, RESTORE) stay as they are.
- **Back up and restore settings.** At the bottom of Settings: **Save settings to a file** writes CraftyCtrl's own settings (how often open screens refresh, how often alerts check, which servers have player alerts, and the two "hide" switches) to a small file, and **Read settings from a file** shows exactly what would change and asks before replacing anything. The file never contains your login, API key, panel address, PIN or push address. Reading a file can switch "Hide in screenshots" and "Hide in recent apps" on but never off, and it never touches the app lock, alerts, push, certificates or plain HTTP.

### Project

- **Checksum list regenerated without the old entries.** `gradle/verification-metadata.xml` was regenerated on CI with the fixed workflow and committed exactly as printed (its SHA-256 matches the log). It now lists only the 412 components the build downloads today; the leftovers from earlier library and build-tool versions are gone.
- **The checksum list no longer collects old entries.** The hand-started workflow that regenerates `gradle/verification-metadata.xml` used to add the new checksums to the existing file, so entries for library versions that are no longer used stayed in it. It now clears the old entries first and writes only what the build uses, and prints the file's SHA-256 so the copy that gets committed can be checked against the log. Nothing in the app changes.
## [2.13.0] - 2026-11-21

Built and checked by CI only: nothing in this release had been run on a phone when it was published. It is the first release built with the new build tools (Android Gradle Plugin 9, stricter code shrinking), so update over your installed version and check that your data and settings are still there.

### Changed

- **The live console does less work per line.** Every console line now gets a number of its own when it comes in, and the list on screen follows lines by that number. Lines that are already on screen are left alone while new ones are added, instead of every visible line being drawn again. Whether a line is an error, a warning or a message from Crafty (its colour, and what the level filter keeps) is worked out once when the line arrives, not every time the console is redrawn or filtered. The last 1000 lines are kept in a buffer that new lines are added to, instead of copying the whole list a few times a second. With the filter on "All" and no search, the lines are shown without going through them at all. The lines, their order, their colours, Follow, search, the level filter and copying a line are the same.
- **Reading back in a full console:** when you have scrolled up (Follow off) and the console already holds its 1000 lines, the line you are reading now stays where it is while new lines come in at the bottom and the oldest ones drop off. It used to slide up by as many lines as were added. Once that line itself drops off, the console moves on as before.
- **Starting the app waits less.** Your Crafty login is kept encrypted by the phone's secure hardware, and reading it could hold up the first screen for a moment. It is now read in the background while the screen is drawn. Nothing asks Crafty before it has been read: the first requests wait for it, as they already waited for you to unlock when the app lock is on. With the app lock on nothing changes: the login stays sealed until you unlock.
- **Newer build tools and libraries; nothing changes in how CraftyCtrl looks or works.** CraftyCtrl is now built with the current stable toolchain: Android Gradle Plugin 8.10.1 → 9.5.1, Gradle 8.14.3 → 9.9.2, Kotlin 2.1.20 → 2.4.21 (with its Compose compiler plugin) and Compose BOM 2025.04.00 → 2026.09.00 (Compose 1.12.1, Material 3 1.4.0). The libraries move to the versions the newest Ctrl apps use: activity-compose 1.10.1 → 1.13.0, core-ktx 1.16.0 → 1.18.0, lifecycle 2.8.7 → 2.10.0, navigation-compose 2.8.4 → 2.9.8, kotlinx-serialization-json 1.7.3 → 1.13.0 and kotlinx-coroutines 1.9.0 → 1.11.0; the Material icons library is now pinned at 1.7.8, the version it already was. OkHttp (4.12.0), Haze (1.6.0), fragment (1.8.6) and biometric (1.2.0-alpha05) stay as they were. No library was added, and CI still checks that no Google Play services, Firebase, ML Kit, Play Core or Tink library is in the app.
- **Compiled against the Android 17 SDK.** Compose 1.12 needs `compileSdk` 37, so that goes from 36 to 37. The Android versions CraftyCtrl runs on and targets are unchanged (`minSdk` 35, `targetSdk` 36), so Android treats the app exactly as before.
- **The app is shrunk by a newer R8.** Android Gradle Plugin 9 compiles Kotlin itself (the separate Kotlin Android plugin is gone from the build files) and brings the R8 version that understands Kotlin 2.4. CraftyCtrl's own keep rules are unchanged.
- The checksums Gradle verifies every download against (`gradle/verification-metadata.xml`) were regenerated on CI for the new versions. Built and checked by CI only; not yet run on a phone.

### Security

- **The signing key is no longer available to the build (the app itself is unchanged).** Until now the release key and its passwords were present in the same GitHub Actions job that runs Gradle, so any build plugin or library could in principle have read them. The build job now has no secrets at all and produces an unsigned APK. A separate job, which checks out no code and runs no Gradle, signs it with `apksigner`, and then refuses to hand it on unless it is signed by exactly the certificate published in SECURITY.md and README.md and its contents are identical to what the build job made. Releases are signed with the same key and the same signature scheme (v2) as before, so updates install as usual. Pull requests are built and checked but never signed (they used to get a throwaway debug key). The first release made this way has not been published yet.
- **The build checks that the published fingerprint and the enforced one are the same.** If `build.yml` ever disagrees with SECURITY.md and README.md about the signing certificate, the build fails.

### Project

- **Builds no longer use a saved Gradle cache.** Other Ctrl apps had builds fail with "Dependency verification failed ... from repository Gradle Central Plugin Repository", and keep failing until the caches were deleted by hand. The cause (reproduced on DateCtrl): with a restored cache Gradle still fetches the plugin files from Maven Central on every build; when Maven Central can't be reached for a moment, Gradle takes the Kotlin plugin "marker" file from the Gradle plugin portal instead, the portal serves a different file under the same name, verification rightly refuses it, and the failed run then saved that state as the cache for every later run. Now every build and the weekly code scan start from a clean Gradle home, and the plugin portal is no longer a plugin source at all (`settings.gradle.kts`): everything the build needs is on Maven Central and Google's Maven. Dependency verification itself is unchanged and as strict as before.

## [2.12.0] - 2026-11-20

**This release encrypts some of what the app stores on the phone. An older version cannot read it afterwards, so export or back up anything you need before you update (details below).** Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Security

- **What server alerts remember between checks is now encrypted on the phone.** To notice a crash, a stop or a player joining or leaving, CraftyCtrl saves what each check saw per server: running or not, crashed or not, how many players were online and **the names of the players online**. That saved state is now encrypted (AES-256-GCM) before it is saved. It is the only thing CraftyCtrl keeps on the phone about what happens on your servers: server lists, stats and console lines are never saved.

  It is encrypted with a new random "data key" kept in CraftyCtrl's private folder (`data.key`), itself encrypted by a key in the phone's secure hardware (the Android Keystore; StrongBox, the separate security chip, on phones that have one). That key needs no PIN or fingerprint, so the alert monitor, the 15-minute background check and push wake-ups keep working while the phone or CraftyCtrl is locked. It is separate from the key that protects your Crafty login and from the app lock, and neither of those changed.
- **How the switch happens.** Nothing is converted up front: the state of each server is replaced by an encrypted copy at the first check after updating. CraftyCtrl reads both the old and the encrypted form, so no alert is missed during the switch.
- **If the key is ever lost** (the phone's Keystore was reset, for example), the encrypted state can't be opened. It is only a memory of the last check, so CraftyCtrl treats those servers as "never seen": the next check sets a new starting point, and one change that happened in between might not be notified. Nothing you entered is lost and there is no error screen. CraftyCtrl never replaces an existing `data.key` by itself, so from then on it saves this state unencrypted as before, until its data is cleared or it is reinstalled.

### Not encrypted, and why

- **The panel address and your user name** (your token was already encrypted): they are read the moment the app opens, also while it is locked, to decide between the sign-in screen and your servers.
- **The panels you accepted plain HTTP for**: checked before every network request, from the first one on.
- **Settings**, the list of servers with player alerts on (server ids only), **the push address from ntfy and its secret token** (needed the instant a push arrives), and the times a stop was last notified (a server id and a time).

### Good to know

- **Going back to an older version:** CraftyCtrl 2.11.11 and older can't read the encrypted state. It would simply start from "never seen" (see above); nothing else is affected.
- The encryption protects this state in a copy of the app's files (a backup pulled off the phone, a stolen phone image). It does not protect against something that can already run code as CraftyCtrl while it is running: the data key is in the app's memory then.

## [2.11.11] - 2026-11-20

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **The server list shows sooner.** For a server whose version Crafty's status doesn't report (a stopped server, for example), CraftyCtrl looks the version up with up to two more requests. It used to do that for one server after the other before showing anything; now the list appears as soon as the servers' status is in, the lookups run side by side, and the version text is filled in a moment later.
- **A busy live console stays smooth.** When a server prints a burst of lines (starting up, generating a world, a long error), the console was redrawn for every single line. New lines are now collected for a twentieth of a second and added together, so the console keeps up without stuttering. The lines, their order, Follow, search and the level filter are the same.

### Security

- **Push messages from ntfy:** the secret token that keeps other apps out is now compared in a way that can't be guessed bit by bit from timing.

## Project updates (2026-11-19)

### Project

- **The weekly code scan no longer fails at random.** CodeQL has to watch the app being compiled, but its build could take the compiled code from Gradle's build cache instead, and then the scan stopped with "CodeQL detected code written in Java/Kotlin but this run didn't build any of it" (and GitHub mailed a failed run). The scan's build now runs with `--no-build-cache`, so the code is always compiled. No app changes, so no new version.

## [2.11.10] - 2026-11-13

A security and privacy check-up. Nothing works differently, and you don't need to sign in again.

### Security

- **Your Crafty login in the phone's security chip:** on phones with StrongBox (a separate security chip, such as Titan M on Pixels), the key that encrypts your saved Crafty token is now made inside that chip, and falls back to the normal Android Keystore on phones without one. This applies when the key is first made (a new install, or after clearing CraftyCtrl's data); a login you already saved stays encrypted with the key it has.
- **Checked build tools:** the build now also checks the SHA-256 of the Gradle build tool it downloads, as it already did for every library.

### Performance

- Reading your saved token no longer opens the Android Keystore again each time, so server alerts and the console connect a little sooner.

## [2.11.9] - 2026-11-12

### Changed

- **Slightly smaller download.** The bundled JetBrains Mono font (numbers, readouts and labels) no longer carries the Cyrillic, Vietnamese and maths-alphabet letters CraftyCtrl never shows itself, which takes about 0.1 MB off the download and 0.2 MB off the installed app. Everything looks the same; if a name or a log line shown in that font uses one of those scripts, those letters are now drawn with your phone's own font.
- **One font file for Space Grotesk instead of four.** Regular, Medium, SemiBold and Bold now all come from one variable font file, which takes about another 0.15 MB off the download. Text should look the same as before.

## [2.11.8] - 2026-11-06

### Fixed

- **No more Retry after unlocking.** CraftyCtrl keeps your login out of reach while it's locked, but open screens kept asking Crafty for updates anyway, so you came back to an error and had to tap **Retry**. Live screens like the server list, Host tab and server overview now wait while the app is locked and refresh the moment you unlock.
- **Screens that load once retry by themselves.** If backups, schedules, files, stats history, server settings, players or plugins showed an error from while the app was locked, unlocking now retries for you, exactly like tapping **Retry**.
- **The first refresh after unlocking doesn't hang.** After your phone has slept or switched networks (for example a VPN reconnecting), the old connection to Crafty can be dead, which made the first request after unlocking hang until it timed out. CraftyCtrl now starts a fresh connection when you unlock.

## [2.11.7] - 2026-11-05

CraftyCtrl now needs Android 15 or newer.

### Changed

- **Needs Android 15 or newer.** Android 13 no longer gets security updates and Android 14's end early 2027, so CraftyCtrl now supports Android 15, 16 and 17 only. On older phones the version you have keeps working, but it won't get updates.

## [2.11.6] - 2026-11-05

Password managers work on the sign-in screen again.

### Fixed

- Password managers can fill the sign-in screen (server address, username and password) again. 2.11.5 hid it, and "can't be undone" confirmations, from every app that reads the screen through accessibility, which also blocked password managers that fill that way; now only the lock screen, the PIN screens and "Forgot PIN?" are hidden from them. Other apps' floating windows are still kept off the sign-in screen and confirmations, and screen readers such as TalkBack keep working everywhere.

## [2.11.5] - 2026-11-05

A security update for the app lock, sign-in and confirmations. Servers, alerts, push and settings work as before.

### Security

- **No floating windows over the app lock, sign-in and confirmations.** While the lock screen, a PIN screen (turning the lock on or off, changing the PIN), "Forgot PIN?", sign-in with your password, or a confirmation to delete a server, file, add-on or schedule, restore a backup, restart, stop or kill a server, or kick, ban or remove a player is showing, other apps' floating windows (chat heads, bubbles, overlays) are hidden on top of CraftyCtrl, so no app can draw over them or trick you into tapping a button. They come back as soon as that screen closes, and everywhere else in the app they keep working. This uses a new permission, "Hide other apps' floating windows", which Android grants at install without asking.
- **Lock, PIN and sign-in screens are hidden from apps that misuse accessibility.** On Android 14 and newer, the same screens are marked sensitive, so only real accessibility tools such as screen readers (TalkBack) can read them, not other apps that use the accessibility API to watch the screen.
- **Stricter requests from other apps.** On Android 16 and newer, other apps can only reach CraftyCtrl in the ways it offers (the launcher, and push messages from your UnifiedPush distributor such as ntfy). A request aimed directly at a part of CraftyCtrl that doesn't accept it is now refused by Android.

### Changed

- **Built for Android 16.** CraftyCtrl now targets Android 16 (API 36). Back gestures and the edge-to-edge layout work as before; on Android 16 the back gesture also shows Android's preview of where Back goes.

### Project

- **Check a download:** the release notes now list the APK's SHA-256 checksum, and the APK has a signed build provenance attestation: `gh attestation verify craftyctrl-2.11.5.apk -R VoidedKN0X/CraftyCtrl` proves it was built by this repo's build workflow from the tagged commit. The signing certificate fingerprint in the README still applies.
- **Checked dependencies:** the build now checks every library and Gradle plugin it downloads against the SHA-256 checksums in `gradle/verification-metadata.xml`, and stops if one doesn't match.
- README: the new permission is in the permissions table, with a "Check a download" note and how dependency verification works.

## [Project updates] - 2026-11-05

### Project

- **Release checks:** from the next release, the release notes list the APK's SHA-256 checksum, and every release APK gets a signed build provenance attestation, so anyone can check with `gh attestation verify` that it was built by this repo's workflow from the tagged commit.
- **Workflow security:** a new zizmor check scans the GitHub Actions workflows on every change to them. Every workflow now starts with no permissions and gives each job only what it needs, and pushing a `v*` tag no longer starts a build (releases are made from `main` only, as before).
- **Code scanning:** CodeQL scans the code every week and on every app change; results go to the repo's Security tab.
- **Dependency checksums:** a new manual workflow writes the SHA-256 checksums of every library and Gradle plugin the build downloads, ready for the build to check them in the next release.

## [2.11.4] - 2026-11-05

A small security update. Servers, alerts, push and settings work as before.

### Security

- **One less way in for other apps.** A component from AndroidX's profile installer let any other app on the phone ask CraftyCtrl to rewrite or skip its app-start performance profile. CraftyCtrl never needed it, so it's removed; start-up works as before.

## [2.11.3] - 2026-11-05

A security and privacy update. Servers, alerts, push and settings work as before.

### Security

- **Your login never follows a redirect to another server.** When your panel (or a reverse proxy in front of it) answered with a redirect to a different server, CraftyCtrl followed it, and for some kinds of redirect it sent the request again with its contents: your username, password and 2FA code when signing in, a console command, or a file you were uploading. CraftyCtrl now refuses to pass any request with contents on to another server and shows an error instead, and never sends your token or cookies there. A redirect from `http://` to `https://` on the same panel still works.

### Privacy

- **One unused permission removed.** The old Android 8 fingerprint permission (`USE_FINGERPRINT`) is gone: fingerprint unlock and the check before restart, stop and kill already use the current biometrics permission, so nothing changes there.
- **No debug logging in release builds.** Debug, verbose and info messages from the libraries CraftyCtrl uses are now stripped from the app, so nothing about your panel can end up in the phone's system log. CraftyCtrl's own code already logged nothing.

### Project

- The build now checks that the Gradle wrapper is an official Gradle release, and fails if any Google Play services, Firebase, ML Kit, Play Core or Tink library ever ends up in the app.
- `.gitignore` also covers `.p12` keys, `local.properties` everywhere and `google-services.json`, so they can't be committed by accident.
- README: every permission in the app is listed with its Android name and what it's for, the ntfy and Minecraft EULA links are listed under Privacy, and the Ctrl series list now has all 28 apps.

## [2.11.2] - 2026-11-04

### Fixed

- **Disks now show on the Host tab.** Crafty sends its list of disks as text written in Python style (with single quotes) instead of proper JSON. CraftyCtrl couldn't read that, so the Storage card only showed your worlds: no disk bars, no **Total storage used** card, and no fill in the Storage tile on the Servers tab. CraftyCtrl now reads this format the same way Crafty's own web panel does, so your disks, their used, total and free space, and the overall total appear.
- **Sizes are written the same way everywhere.** World sizes, memory and the new totals mixed styles, for example "92.3GB" next to "92,6 GB". All sizes now use one style with a space and a dot, like "92.3 GB" and "11.3 GB of 32.0 GB".

## [2.11.1] - 2026-11-04

### Changed

- **Total storage at a glance.** The Host tab now opens its storage section with a **Total storage used** card: all your disks added up, for example "120 GB / 500 GB · 24%", with a bar, how much is free and how many disks that covers. The per-disk meters and the Worlds list follow below it.
- **The Storage tile on the Servers tab shows the total.** It used to show only the first disk; it now adds up every disk, so the used and total space and the bar match the Host tab.

## [2.11.0] - 2026-11-04

### New

- **See how much space each world takes.** The Storage card on the Host tab now has a **Worlds** list with every server's world size, biggest first, and a total when you have more than one server. It shows up even when your panel doesn't report its disks.
- **Free space for each disk.** Each disk on the Host tab now shows how much space is left next to used and total, for example "120 GB of 500 GB · 380 GB free".

### Fixed

- **Disk usage shows again.** Crafty reports how full each disk is under a different name than CraftyCtrl was reading, so the disk meters on the Host tab had no bar and the Storage tile on the Servers tab showed no fill. The meters now fill in correctly and turn amber at 75 % and red at 90 % full.
- **Each disk shows once.** When Crafty runs in Docker, the same disk is often mounted in several places, and system files like `/etc/hosts` show up as disks. These duplicates are now hidden, so every real disk appears once under its main path.

## Project updates (2026-11-03)

### Project

- **README:** the Ctrl series list now links to ChatCtrl, the Matrix chat app in the series. No app changes, so no new version.
- **README:** the Ctrl series list now includes SumCtrl, the offline calculator, unit converter and work-tools app. No app changes, so no new version.

## Project updates (2026-11-02)

- **New SECURITY.md** explaining how to report a security problem privately through GitHub's **Report a vulnerability** button instead of a public issue, what counts as a security problem for CraftyCtrl, and the SHA-256 fingerprint of the release signing key
- **Issue forms**: opening a new issue now offers a **Bug report** form (what happened, steps, CraftyCtrl, Android and Crafty Controller versions, where you installed it from) and a **Feature request** form, plus a link to report security problems privately. Blank issues are turned off
- **README: Install** now says exactly what to tap on the Releases page: the `.apk` file under **Assets**, not the "Source code" files
- **README: new "Is it safe to install?" section** covering the open-source code, releases built by GitHub Actions, the release signing key and its fingerprint (to check with AppVerifier), and a table of every permission CraftyCtrl asks for and why
- **README: new "How CraftyCtrl is made" section**, saying plainly that it's a one-person project written with the help of AI (Claude, by Anthropic)
- **README: other changes**: the empty Screenshots section is gone, Requirements now says Crafty's own self-signed certificate isn't accepted for HTTPS, Support points to the issue forms and SECURITY.md, the Ctrl series table lists every current app, and the License section has a clearer not-affiliated note
- No app changes, so no new version

## [2.10.2] - 2026-11-02

### Fixed

- **Bottom sheets no longer show a stray grey box or outline.** The thin border added to bottom sheets in 2.7.0 wasn't drawn where the sheet actually is. Android places the sheet after drawing that border, so the border appeared as a grey rectangle partway down the open sheet, sometimes cutting across its first row, plus a stray rounded outline near the top of the screen. Sheets now have no outline at all: a plain card-coloured surface (near-black in dark mode, white in light mode) with 26 dp rounded top corners. The dimmed background behind them already sets them apart. Their contents, drag handle and behaviour are unchanged. This fixes:
  - the pickers in **Settings** (alert interval, Lock again, refresh interval)
  - the player sheet on a server's Overview (**Manage a player by name**, or tapping an online player)
  - the schedule editor in the **Schedules** tab (new or edited scheduled task)
  - the backup settings sheet in the **Backups** tab
- Dialogs keep their thin border, which was always drawn in the right place, and popup menus keep the look from 2.10.1

## [2.10.1] - 2026-11-02

### Fixed

- **Popup menus no longer show a grey box.** Menus still had Material's default shadow, which Android draws inside the menu's own popup window. It showed as a grey, square-ish edge around the menu, most visible in light mode. Menus are now flat Signal surfaces: the card colour (near-black in dark mode, white in light mode), 16 dp rounded corners, a thin 1 dp border, and no shadow or tint. Menu text and icons use the normal text and grey colours of the current mode. Nothing in the menus changed, only how they look. This applies to:
  - the **⋮** menu on a server (management pages, Update server software, Clone server, Diagnostics, Delete server)
  - the **Add** menu in a server's **Files** tab (new file, new folder, upload)
  - the **⋮** menu on each file or folder in **Files** (rename, move, copy, extract here, delete)
  - the drop-down pickers for choice settings in **Server settings** (server.properties)
  - the Minecraft version picker when **creating a server**

## [2.10.0] - 2026-10-25

### Changed

- **Plain HTTP panels work now.** If your Crafty panel runs on your home network without HTTPS, type `http://` in front of its address when signing in. Before, CraftyCtrl refused any `http://` address with "Use an https:// address"
- **A warning comes first.** Signing in to an `http://` panel opens **Use an unencrypted connection?**, which explains that your API key or password, your login token, the console and everything else are then sent unencrypted, so anyone on the network can read them: fine on your home network or over a VPN, risky anywhere else. CraftyCtrl only connects after you tap **Use HTTP**; **Cancel** leaves you on the sign-in screen. While you type an `http://` address, a red line under it says it isn't encrypted
- **Your choice is remembered for that panel** (its address and port), so server alerts, push checks and signing in again work without asking again. **Forgot PIN?** on the lock screen forgets it along with the rest
- **"Not encrypted (HTTP)"** now shows next to the panel address on the Servers tab and on the You page (tap your profile picture) when you use an `http://` panel
- **The live console works on HTTP panels too**: it connects over `ws://` to an `http://` panel and over `wss://` to an `https://` one, as Crafty's own web panel does
- An address typed without `https://` or `http://` still means HTTPS

### Security

- **HTTPS stays the default and is never quietly dropped.** CraftyCtrl never switches an `https://` panel to HTTP, never follows a redirect from HTTPS to HTTP, and never sends your login over HTTP to an address you didn't accept; such a connection is blocked with "Blocked an unencrypted (HTTP) connection"
- **Mojang's name lookup (`api.mojang.com`) and Crafty's download catalog (`jars.arcadiatech.org`) are always HTTPS**, on every redirect as well, whatever you choose for your own panel
- Certificates are checked as before: only certificates Android itself trusts are accepted for HTTPS panels
- Push from Crafty through ntfy is unchanged: your push address and the webhook setup work the same with an `http://` or `https://` panel

## [2.9.1] - 2026-10-25

### Fixed

- **No more crash when you close the app with the app lock set to lock immediately.** Pressing Back on the Servers screen or swiping CraftyCtrl away from recent apps locked the app as it closed, and the lock screen then tried to open on a screen that was already gone, which could crash the app. The app still locks as before and opens locked next time; the lock screen just waits until CraftyCtrl is actually on screen
- **The live console no longer keeps a connection open after you leave it.** When the console lost its connection and reconnected around the moment you switched tabs, left the server or left the app, a late message from the old connection could make CraftyCtrl forget the new one without closing it, so it kept streaming in the background. Late messages from old connections are now ignored, and a connection that can't close cleanly is cut off at once
- **Turning on fingerprint unlock in Settings no longer crashes** when Android refuses to show the fingerprint prompt (for example while the app is being left); it shows the usual "couldn't set up fingerprint unlock" message instead
- **Diagnostics no longer crash when the app locks while they run**: the report stops and shows that CraftyCtrl is locked
- **A background check that Android stops early** (out of time, or the network went away) no longer reports itself finished a second time

### Security

- **Turn off on the ongoing alerts notification** now does everything turning alerts off in Settings does: with the app lock on, the separate copy of your Crafty login that alerts use while locked is deleted, and what alerts last saw is forgotten. Before, the copy stayed on the phone until you next opened Settings
- **A push address from ntfy is only accepted when it's a valid web address**, so a malformed one can't be shown or set up as a webhook

## [2.9.0] - 2026-10-25

### New

- **Push from Crafty through ntfy.** Under **Settings > Notifications** there's a new **Push from Crafty** section. Install the ntfy app (from F-Droid), connect it to your own ntfy server and turn on **Receive Crafty webhooks**: CraftyCtrl registers with ntfy (UnifiedPush, and only ntfy) and shows its **push address**. Tap it to copy it; it's copied as sensitive, so it stays out of clipboard previews
- **Set up webhooks on all servers.** One button adds a webhook named CraftyCtrl to every server on the panel through Crafty's API (Crafty 4.4 or newer), pointing at your push address, for **Server Start, Server Stop, Server Crash and Server Killed**. Tapping it again updates those webhooks instead of adding new ones. If your Crafty doesn't know every event, it falls back to start and stop. Your account needs permission to change the servers' webhooks
- **Or set it up by hand:** the same section shows exactly what to enter in a server's **Webhooks** tab in Crafty (provider Discord, the push address as URL, the four events and the message line `CRAFTYCTRL|{{ event_type }}|{{ server_id }}|{{ server_name }}`), with a button to copy the message
- **Every push makes CraftyCtrl check your servers straight away.** A stop, kill or crash push is confirmed with Crafty first (a stop has to last 20 seconds, so a restart doesn't alert), and a stop that was already notified isn't notified again by the next check. Anyone who learns the push address can only make CraftyCtrl check; they can't make it show false alerts
- **Choose how alerts run.** With push on, **Alerts run as** offers **Foreground monitor** (as before: checks every 15 or 30 seconds or 1 or 5 minutes with a quiet ongoing notification, and pushes add an extra check at once) or **Push only**: no service in the background and no ongoing notification. Each push starts a check, and a check every 15 minutes catches anything a push missed. Without ntfy installed, alerts always use the foreground monitor
- **Player join and leave alerts.** A new **Player alerts** section lists your servers with a switch each (all off at first). For the servers you switch on, CraftyCtrl notifies when a player joins or leaves, with the player's name and the server's name, for example "Steve joined Survival", and how many players are online now. Player notifications are grouped into one with a summary of the latest joins and leaves, and have their own notification channel, **Players joining and leaving**, so you can set their sound separately. Names come from Crafty's online player list, or from the console's "joined the game" / "left the game" lines when the list has none. Crafty has no webhook for players, so they're noticed by the next check (within seconds to minutes with the foreground monitor, within 15 minutes or at the next push with push only). A failed ping that briefly reports 0 players doesn't count as everyone leaving
- **The console is now live.** It connects to Crafty's own WebSocket (the one the web panel's terminal uses), so new lines appear the moment the server prints them instead of every couple of seconds. A **LIVE** label with a violet square shows above the console while it streams; **POLLING** with a grey square means it's refreshing the log the old way. If the connection drops, CraftyCtrl reconnects on its own (after 2, 4, 8 … up to 60 seconds) and refreshes the log meanwhile, and after reconnecting it fills in anything printed while it was away. The socket closes when you leave the Console tab or the app, and isn't opened while the app is locked. Commands are still sent the way Crafty expects them, through its command API

### Changed

- **The Server alerts description says what alerts do now**: stops and crashes, and player joins and leaves on the servers you pick. With push only it explains that there's no ongoing notification and checks run every 15 minutes as a fallback
- **The foreground monitor's description in Android's settings** (what Android shows for its special-use service) now says it notifies when a server stops or crashes, and when players join or leave the servers you picked. It used to promise player joins while the app didn't send them
- **Alerts remember what they last saw**, so a check after a push or after the phone restarts still compares with the one before and doesn't miss a stop or a join. Turning alerts off or signing out forgets it
- **"Server alerts paused"** (when Crafty signs the phone out) is now one notification that's replaced rather than stacked
- After a command, the console no longer reloads the whole log while it's live: the reply streams in

## [2.8.0] - 2026-10-25

### New

- **Light mode that follows the device theme.** CraftyCtrl now switches between **Signal Dark** and the new **Signal Light** on its own, whenever your phone switches between dark and light mode (including scheduled or sunset-to-sunrise dark mode). There's no setting for it and no theme picker: the app always matches the phone. Material You and wallpaper colours stay off in both modes
- **Signal Light colours**: a warm off-white background (#F5F5F1), white cards and sheets with a thin light-grey border, near-black text (#0B0B0D) and grey secondary text (#5C5C64)
- **The violet accent is the same in both modes.** Hero cards, main buttons, the selected tab, switches that are on, the lock badge, your profile picture on the Profile page and entered PIN squares keep the #B48CFF fill with near-black content
- **A deeper violet for text and icons in light mode** (#6A3BDB), because the fill violet is too pale to read on white. It's used for the slash in the CRAFTY/CTRL wordmark, running-server status words and squares, the focused text-field border and cursor, the selected option in pickers, the selected tab in tab rows, link-style buttons such as **Allow**, dialog icons, the CPU line in stats charts and the outlined fingerprint key on the lock screen. In dark mode these stay #B48CFF

### Changed

- **Every screen works in both modes**: the Servers and Host tabs, a server's Overview, Stats, Files, Backups and Schedules tabs, the management pages (server.properties, players, add-ons, logs, options), creating a server, the sign-in screen, Profile, Settings, the lock and PIN screens, dialogs, bottom sheets and menus
- **The status bar and navigation bar** take the background colour of the current mode, with light icons in dark mode and dark icons in light mode. They update straight away when the phone switches. The app also starts on the right background colour, so there's no dark flash in light mode
- **The floating bottom bar** in light mode is white at 92 % with a thin grey border; the selected tab is still the violet block
- **Switches in light mode**: violet with a near-black knob when on, light grey with a grey knob when off
- **Progress bars and usage meters in light mode**: a light grey track with a near-black fill (amber and red as they fill up)
- **Errors** are red #D93636 in light mode (#FF6B6B in dark), and error banners use a pale red background
- **The lock screen in light mode**: white keypad keys with a thin border, empty PIN squares outlined in grey, entered squares violet
- **The console stays dark in both modes**, as do the log viewer under **Logs**, the file editor and the **Diagnostics** report. They keep the near-black background and log colours (white text, amber warnings, red errors) so logs read the same as in a terminal
- The server-state colours (running, starting or updating, crashed, stopped) are tuned for each mode so they stay readable

## [2.7.0] - 2026-10-25

CraftyCtrl gets the new **Ctrl / Signal** look, the design every Ctrl app now shares. Only the look changes: every screen, feature, button and setting works exactly as before.

### New

- **The Signal look, everywhere.** A near-black background (#08080A), flat dark cards with a thin border, and one violet accent colour (#B48CFF) for the things that matter: running servers, the selected tab, switches that are on and main buttons
- **New fonts, built into the app.** Space Grotesk for all text and headings, and JetBrains Mono for numbers, stats, labels, the console and file editor. Both are bundled under the SIL Open Font License 1.1, with no font downloads and nothing from Google. The licence texts ship inside the app (`assets/licenses`) and are credited in the README
- **New Servers overview**, laid out like ProxCtrl's. A **CRAFTY/CTRL** wordmark at the top left, a mono "Panel · online" label and a big **Servers** title, then a violet hero card with the total **players online** across your running servers (and their combined slots), the panel's CPU in its corner and a live CPU bar chart. Under it are **Memory** and **Storage** cards with the panel machine's usage and a thin bar. The server list follows as plain rows: port on the left, then name, version, players and memory, and on the right the state in mono with a small coloured square (violet running, amber starting or updating, red crashed, grey stopped)
- **New Host tab**: CPU load as the violet hero card (with the live CPU bars), **Servers running** and **Players online** as cards, then the System, Storage and Machine cards as before
- **New server Overview hero**: while a server runs, its violet hero card shows the players online out of the maximum (or CPU when Crafty doesn't report players), how long it has been up and a live CPU bar chart, with **CPU** and **Memory** cards and their bars underneath. A stopped or crashed server shows its state in a plain card instead

### Changed

- **Top bars** no longer have a coloured fill. The main tabs show the **CRAFTY/CTRL** wordmark on the left (the slash in violet), with Broadcast and your profile picture on the right. Other screens have a square back button and the title in Space Grotesk. The ⋮ menu on a server is now a square button too
- **Your profile picture** is now a rounded square with your initials (or the placeholder figure for API-key sign-ins) and a small violet square at its corner while you're connected. Tapping it still opens the You page
- **Bottom tabs** (Servers / Host, and a server's Overview, Console, Stats, Files, Backups and Schedules) are a floating dark bar with a thin border. The selected tab is a violet block with its icon and name, the other tabs show just their icon. Content scrolls clear of the bar
- **Switches** are rounded rectangles: violet with a dark knob when on, dark grey with a grey knob when off. They still read out as switches to TalkBack
- **Buttons**: main actions are violet with dark text, other buttons are dark with a thin border. Corners are 16 dp throughout, and **Start**, **Connect** and **Create server** are taller (56 dp)
- **Text fields** are dark with a thin border and turn violet while you type. Search fields are no longer pill-shaped
- **Cards** have 22 dp corners and a thin border; section headings are small upper-case mono labels instead of coloured titles
- **Progress bars and usage meters** are 6 dp tall with rounded ends, white on a dark track (amber and red as they fill up)
- **Status dots** are small rounded squares instead of circles, and state names are shown in mono capitals
- **The console** sits on the deepest black in JetBrains Mono, in a bordered card. The send button is a violet square
- **Stats charts**: CPU is drawn in violet, memory in white and players in grey, with the current value in large type
- **Dialogs and bottom sheets** are dark cards with 26 dp corners and a thin border
- **The lock screen**: a violet rounded-square lock badge, a "VKNXWORKS · CTRL" label and a big **Locked** title. The PIN is shown as small squares (violet when entered), and the keypad has three columns of tall rounded keys in JetBrains Mono. The fingerprint key, outlined in violet, sits bottom-left on the keypad, and the delete key is icon-only. How the lock works is unchanged: same PIN rules, fingerprint unlock, wrong-PIN wait and Forgot PIN
- **The PIN screens** for turning the lock on or off and changing the PIN use the same keypad, with **Next** or **Done** as the outlined key bottom-left
- **The You page** is now titled **Profile**. It shows a large violet picture with your initials, your name and the panel address in mono, then grouped sections with mono labels and thin dividers. **Support CraftyCtrl** is a violet button at the bottom (it moved there from the About list), above the version line and a "GOOGLE-FREE · TELEMETRY-FREE · ARM64" footer
- **Settings** groups use the same look: mono labels ("NOTIFICATIONS", "PRIVACY"…), dark bordered cards with dividers between rows, plain outlined icons and the new switches. **Hide in screenshots** and **Hide in recent apps** are still off until you turn them on
- **Sign-in screen**: the CRAFTY/CTRL wordmark over a big CraftyCtrl title, and a violet API key / password switcher
- The status bar and navigation bar always match the dark background, with light icons, and the app starts on the same dark colour

### Removed

- **The Appearance section in Settings is gone**, with its **Theme** (Follow system, Dark, Light, Pure black) and **Dynamic colour** options. CraftyCtrl is now always dark with the Signal colours and no longer takes colours from your wallpaper. A theme you picked before is ignored

## [2.6.4] - 2026-10-22

### Fixed

- **Server alerts now actually get permission to notify you.** On Android 13 and later an app has to be allowed to show notifications, and CraftyCtrl only asked at the moment you turned on **Server alerts**. If notifications were blocked later (or never allowed), the switch still showed "on" while every alert, and the quiet "Server alerts on" notification, was silently dropped. Now, when server alerts are on and notifications aren't allowed, CraftyCtrl asks for them once by itself as soon as you're signed in and unlocked, and never nags again after that.
- **The Notifications section in Settings tells the truth.** While notifications are blocked, the **Server alerts** switch no longer shows "on". A **Notifications are blocked** row appears instead, explaining that alerts are paused, with an **Allow** button: it shows Android's permission dialog while Android still offers it, and otherwise opens CraftyCtrl's notification settings. Coming back from there updates the section straight away, and alerts start again on their own once notifications are allowed. A **Turn off server alerts** row lets you switch them off completely instead.
- **Alerts no longer run in the background when they can't reach you.** With notifications blocked, the alerts service stays stopped instead of checking your servers for nothing, and picks up again the next time you open CraftyCtrl with notifications allowed.
- Showing Android's notification dialog or settings no longer locks the app when you come back to it.

## [2.6.3] - 2026-10-21

### Fixed

- **Fingerprint unlock works again after you leave the app.** Once you'd left CraftyCtrl with the back gesture or by swiping home, the lock screen could stop asking for your fingerprint when you came back, and tapping **Use fingerprint** then did nothing either; only the PIN worked until the app was force-closed. The fingerprint prompt was asked for while CraftyCtrl was still coming back on screen, and the phone dropped it without answering, which left the prompt stuck as "already open". Now the prompt only opens once CraftyCtrl is fully back on screen, a prompt that never answered can't block the next one (tapping **Use fingerprint** always opens a fresh one), and the lock screen offers your fingerprint again every time you come back to it. The same applies to the prompt for turning on fingerprint unlock in **Settings**.

## [2.6.2] - 2026-10-21

### Privacy

- **No hidden dependency list in the APK**: Android's build tools used to tuck an encrypted list of the app's libraries, readable only by Google, into the APK's signature block. It's no longer added, so the APK holds nothing that only Google can read and passes F-Droid's check for it. Nothing changes in the app itself.

### Changed

- The "not in file" note next to a setting in **Server settings** is now one text with the setting's name in it, ready for translation. It looks the same as before
- The "e.g. 1.21.4" hint in the Minecraft version field when creating a server comes from the same text list as everything else

## [2.6.1] - 2026-10-21

A tidy-up release: all of CraftyCtrl's text now lives in one place.

### Changed

- **All text is now in one place, ready for translations.** Every label, message, notification and error the app shows now comes from a single list instead of being written into the code
- **Counts read properly for one and for more than one**: "1 server" and "3 servers", "1 player online", "Save 1 change", "Fix 1 invalid value", "1 core", "1 day", "1 minute" and "15 seconds" in the alert and refresh intervals, and "Every hour" or "Every 5 hours" for schedules (also for seconds, days and weeks)
- **Delete server** now says "The server is removed from Crafty (it will be stopped first). This can't be undone." as one sentence, and the **Restore** warning reads as one message too
- **The countdown warnings sent to players** ("Server restarting in 5 minutes.") and the in-app message when a countdown action fails ("Restart failed.") are worded the same way as the rest of the app
- The repeat units in the schedule editor (minutes, hours, days) and the min, avg and max under the stats charts now come from the same text list, ready for translation

## [2.6.0] - 2026-10-21

Settings now open from your profile picture, the same in every Ctrl app.

### New

- **Your profile picture at the top right** of the Servers and Host tabs. It shows the first letter of your Crafty username, or the round placeholder picture the other Ctrl apps use when you signed in with an API key. Tapping it opens the new **You** page
- **The You page** shows who you're signed in as and how (username and password, or an API key), which Crafty panel you're connected to, then **Settings** and **Sign out**, and **About** (Support CraftyCtrl, Report a bug, Source code, Licence) with the version underneath, in the same layout as NaviCtrl, MemoCtrl, ProxCtrl and TrueCtrl
- **Sign out asks first** and says what it does: CraftyCtrl forgets your login on this phone and server alerts stop until you sign in again, while the panel address and username stay filled in. Before, Sign out in the menu signed you out straight away

### Changed

- **Settings moved to your profile picture**: before, Settings was in the **⋮** menu on the Servers screen. Now tap your profile picture, then **Settings** for Appearance, Notifications, Privacy and security and Live stats. It's the only way in, as in every Ctrl app
- **The ⋮ menu on the Servers screen is gone.** **Broadcast** is now its own megaphone button next to your profile picture, and **Sign out** is on the You page
- **About moved from the bottom of Settings to the bottom of the You page**, with the same four rows
- **README**: Getting started says where Settings, Sign out and About are; the App lock, Privacy and Support sections say "tap your profile picture" instead of "⋮ › Settings"

## [2.5.4] - 2026-10-21

### Changed

- **Hide in screenshots** and **Hide in recent apps** are now two separate switches in Settings › Privacy and security, both off by default, the same in every Ctrl app. Hide in screenshots makes screenshots and screen recordings show a blank screen; Hide in recent apps shows a blank card in the recent-apps view instead of the app (screenshots still work). Before, one setting, "Hide content in screenshots & recents", did both and was on unless you turned it off, and the recent-apps view was always blank. **What changes for you:** if you had turned that setting on yourself, both new switches are on. If you never changed it, both are now off, so screenshots work and the recent-apps view shows CraftyCtrl; turn them on if you want the old behaviour. With the app lock on, the recent-apps view always shows a blank card.
- **Always protected, whatever the switches say:** sign-in, the lock screen, the PIN screens, the file editor and server settings are never in screenshots, screen recordings or casting.
- The app lock's text and the Privacy and security rows now come from the app's translatable text resources, with the same wording as the other Ctrl apps. Nothing else changes in how they work.
- **README**: the App lock section now uses the same wording as the other Ctrl apps and describes the two switches.

## [2.5.3] - 2026-10-21

### Security

- **The lock screen and the PIN screens are never in screenshots, screen recordings or casting**, whatever "Hide in screenshots and recent apps" is set to, the same as sign-in already was. A recording would otherwise show which keys of the PIN pad were pressed. This applies to the lock screen, and to choosing, changing or confirming your app PIN in Settings.

## [2.5.2] - 2026-10-21

The app lock and Settings now look and work the same as in every other Ctrl app.

### Changed

- **New lock screen look**, the same as in the other Ctrl apps: a round lock badge, a bigger PIN pad with a short buzz and shake on a wrong PIN, a spinner while the PIN is checked, and **Forgot PIN?** (which still asks first, then signs out and resets).
- **Turning the app lock on, changing the PIN and turning the lock off now use the same full-screen PIN pad** as the lock screen, instead of a dialog with text boxes. Choosing a PIN asks for it twice; changing it asks for your current PIN first; turning the lock off asks for your PIN.
- **Settings are grouped like in the other Ctrl apps**, in this order: **Appearance**, **Notifications** (server alerts, how often to check, and checking while the screen is off), **Privacy and security**, **Live stats** and **About** at the bottom. The rows have the same look as the other apps, and choices such as **Lock again**, **Check every** and **Refresh open screens every** open a list to pick from.
- **Privacy and security** has the same rows, wording and icons as every Ctrl app: **App lock**, **Change app PIN**, **Unlock with fingerprint**, **Lock again** and **Hide in screenshots and recent apps** (formerly "Hide content in screenshots & recents"). The App lock and Privacy sections are now one section, and its note says what CraftyCtrl connects to and, when server alerts are on, that they keep their own Keystore-encrypted copy of your login so they work while the app is locked.
- **Theme choices are the same as in the other Ctrl apps**: Follow system, Dark, Light or **Pure black**. Pure black is now one of the themes instead of a separate switch: if you had Dark with pure black on, you now get the Pure black theme; with "System" and pure black on, CraftyCtrl follows the system with the normal dark colours (pick Pure black again if you want it). "Material You colours" is now called **Use wallpaper colours**.
- **The fingerprint prompts** now say what they're for ("Confirm it's you to manage your servers" when unlocking, "Confirm your fingerprint" when turning fingerprint unlock on), and turning fingerprint unlock on says so if it couldn't be set up.
- **README**: a new App lock section that explains the PIN, fingerprint unlock, the wrong-PIN wait, Lock again, hiding the app in screenshots and recent apps, how server alerts work while locked, and Forgot PIN. The Ctrl series table now lists AdCtrl and MemoCtrl.

## [2.5.1] - 2026-10-21

### Security

- **Trips out of the app no longer skip the lock if you stay away.** The file pickers, links and the battery settings screen still don't count as leaving the app, but if you don't come back within 5 minutes (or your "Lock again" time, if that's longer), CraftyCtrl locks anyway. Before, such a trip never locked, however long you were gone.

## [2.5.0] - 2026-10-21

The app lock now works the same way in every Ctrl app, with the strongest protection of the options we compared.

### Security

- **Your Crafty login is encrypted with your PIN while CraftyCtrl is locked.** The key that decrypts it only exists in memory while the app is unlocked and is wiped the moment it locks, so a locked app, or a copy of its files, can't use your token. The screens underneath the lock keep their place and unsaved edits, but can't reach Crafty until you unlock.
- **The PIN can't be guessed off the phone.** It's never stored. It's stretched with 600,000 rounds of PBKDF2 (up from 60,000) and mixed with a secret held in the phone's secure hardware (StrongBox where available), so copying CraftyCtrl's files to a computer isn't enough to try PINs there.
- **Fingerprint unlock has to unlock that key**, so it can't be faked on a rooted phone. Only strong biometrics count, such as the fingerprint sensor, not face unlock that only uses the camera, which a photo can sometimes fool. The PIN is needed after the phone restarts and at least every 72 hours, like Android's own screen lock. Adding a new fingerprint turns fingerprint unlock off until you turn it on again.
- **Wrong PINs still lock the screen**: after 5 tries you wait 30 seconds, doubling with every further 5 wrong tries up to 15 minutes. Restarting the app or the phone, or changing the clock, doesn't reset the wait. Checking your current PIN in Settings (to change it or turn the lock off) counts towards it too.

### Changed

- **One-time update when you first unlock.** Enter your PIN once to move it to the new lock. Fingerprint unlock can't be used for this one unlock, and you have to turn it on again afterwards in **Settings > App lock**.
- **PINs need 6 to 12 digits**, and very obvious ones (like 111111 or 123456) are refused. An older 4- or 5-digit PIN unlocks this one time, then you choose a new one before the app opens.
- **"Lock again" has new choices:** as soon as you leave the app (now the default), after 1, 5 or 15 minutes, after 1 hour, or only when the app restarts. If you had "30 s" or never changed it, it's now "as soon as you leave the app".
- **Picking a file to upload, opening the EULA or a link, and opening battery settings from CraftyCtrl no longer count as leaving the app**, so the lock doesn't ask again when you come back from them.
- **Server alerts with the app lock on**: alerts keep their own copy of your Crafty login (encrypted with the phone's Keystore, as before) so they keep working while the app is locked. Settings says so under Server alerts. Turning alerts off deletes that copy.
- **"Forgot PIN?" asks first, then signs out and forgets everything on the phone**: the login, the panel address and username, the PIN and the fingerprint key. Server alerts are turned off. Your servers on Crafty aren't touched.
- **README**: the app lock line describes the new PIN, fingerprint unlock and encrypted login.

## [2.4.14] - 2026-10-20

### Changed

- **64-bit ARM phones only.** CraftyCtrl now ships only the 64-bit ARM (arm64-v8a) build that nearly every phone from the last several years uses, like every Ctrl app, so the download is smaller. Old 32-bit phones and x86 devices (emulators, some Chromebooks) are no longer supported.
- **README**: Requirements say 64-bit ARM phones only

## [2.4.13] - 2026-10-20

### Privacy
- **Google-free and de-Googled.** CraftyCtrl has no Google Play services, Firebase or other Google services and never contacts Google. This release removes the last mention of Google from inside the app (a note in the app's setup about emoji fonts), so nothing Google-related is left in it. Nothing changes in how the app works: emoji still use your phone's own emoji font, and CraftyCtrl works the same on de-Googled phones (GrapheneOS, CalyxOS, /e/OS, LineageOS without Google apps).

### Changed
- **README**: the "Google-free" line now reads "Google-free and de-Googled" and names the de-Googled phones CraftyCtrl works on.

## [2.4.12] - 2026-10-20

### Privacy
- **No more usage stats: CraftyCtrl is now telemetry-free.** The optional anonymous usage stats are gone completely, along with the Usage stats setting and the one-time question after sign-in. The app no longer contacts VKNXWorks' stats server at all, and the settings it used are deleted from your phone when you update. CraftyCtrl now only talks to your Crafty panel, plus the Mojang player lookup and Crafty's server version catalog when you use those features.

### Changed
- **README**: a Screenshots section (screenshots are coming soon), and a link preview image (`.github/assets/social-preview.png`) with CraftyCtrl's icon, name and summary, for when the repo is shared on Reddit, Discord or elsewhere. It also gets a "Telemetry-free" badge and tag, and a Privacy section listing exactly what CraftyCtrl connects to, in place of the old Usage stats section.

## [2.4.11] - 2026-10-19

### Changed
- **One About section in every Ctrl app**: Support, Report a bug, Source code and Licence (GPL-3.0), with the version underneath, at the bottom of Settings (⋮ → Settings on the Servers screen). The rows are in the same order, with the same wording and icons, as in the other Ctrl apps. The new **Report a bug** row ("Found a problem or have an idea? Open an issue on GitHub") opens CraftyCtrl's issue tracker, the old "Source code and issues" row is now simply **Source code**, and the installed version ("CraftyCtrl 2.4.11 · VKNXWorks") is shown under the section.

## [2.4.10] - 2026-10-19

### New
- **Support CraftyCtrl** under Settings → About opens VKNXWorks' GitHub Sponsors page in your browser. CraftyCtrl is free and open source, and this is the place to sponsor its development if you'd like to. Settings is in the ⋮ menu on the Servers screen.
- **New About section at the bottom of Settings.** Besides **Support CraftyCtrl** it has **Source code and issues**, which opens CraftyCtrl's GitHub page where you can read the code and report bugs, and **Licence**, which opens the GNU General Public License v3.0 that CraftyCtrl is released under.
- The README's **Support the project** section now also points to the **Support CraftyCtrl** button.

## [2.4.9] - 2026-10-19

### Fixed
- **Fingerprint and face unlock really works again.** Since 2.4.1 the lock screen is drawn in a window of its own, so it also covers menus and dialogs that were open when the app locked. From inside that window the lock screen couldn't find the app it belongs to, which the fingerprint prompt has to be attached to, so it quietly treated biometrics as unavailable. It never showed the prompt, and the fingerprint button on the lock screen was missing too, leaving only the PIN pad. The lock screen now finds the app correctly, so the prompt opens when you return to CraftyCtrl and the fingerprint button is back.

### Security
- **Stop, restart, kill, delete, restore and update can't skip the fingerprint check.** If the app couldn't attach the fingerprint prompt to the screen, these actions went ahead without asking. That couldn't happen on the screens where these buttons are today, but they now refuse instead of skipping the check, and they use the same, more robust way of finding the app as the lock screen.

## [2.4.8] - 2026-10-19

CraftyCtrl is now completely Google-free. Nothing changes in how you use it.

### Privacy
- **Emoji no longer make CraftyCtrl ask Google for a font.** A standard Android library inside the app asked Google Play services for a downloadable emoji font every time CraftyCtrl started, which could make Google Play services fetch that font from Google. This lookup is now switched off: emoji are drawn with your phone's own emoji font. On phones without Google Play services nothing changes; on other phones, emoji can look slightly different if the phone's built-in emoji font is older.
- **Checked: CraftyCtrl is Google-free.** It contains no Google Play services, Firebase, ML Kit, Google Cast or Play Core, and it doesn't load fonts or anything else from Google's servers. It also never switches server addresses by itself: it always uses the address you set up, and only you can change it.

### Changed
- **README: new Google-free line** under Requirements: works without Google Play services, contains no Google libraries that contact Google, and draws emoji with your phone's own emoji font.

## [2.4.7] - 2026-10-19

### Fixed
- **Fingerprint and face unlock works again.** With "Lock again after leaving the app" set to **Immediately**, the app locks while it's going to the background. The fingerprint prompt was requested at that moment, which Android silently ignores, and the app then didn't ask again, so you only got the PIN pad. The prompt now opens only once the lock screen is actually on screen, opens again every time you come back to the app, and opens again if Android closes it (for example when the screen turns off). Tapping **Use PIN** still keeps it closed until you leave and come back, or tap the fingerprint button.

### Changed
- **README brought up to date with CraftyCtrl 2.4.6.** The feature list now matches the app: restart asks for your fingerprint or face too (not only stop and kill), and the list now mentions the broadcast to every running server, the player actions (message, kick, ban, make operator, game mode, clear inventory), the typed confirmations for restoring a backup and deleting a server, alerts that work with the app closed, hiding the app in screenshots and Recents, and the theme options. Getting started now mentions the 2FA code and that a password is never stored, only the token Crafty sends back. Requirements now say the notification permission is only needed for server alerts. No change to the app itself.
- **Changelog: the 2.4.5 heading is back.** It was lost when the 2.4.6 notes were added, so the new app icon looked like part of 2.4.6.

## [2.4.6] - 2026-10-19

A privacy review of the new optional usage stats and of every connection the app makes. The stats are still off unless you said yes.

### Security
- **Switching usage stats off now throws away anything not yet sent.** Before, a stat recorded just before you switched them off could still be waiting in the app, and if you switched stats back on within a few seconds it could have been sent after all. Now everything waiting is discarded the moment you switch stats off, so nothing recorded before that point can ever go out.

### Changed
- **README: every connection the app makes is now listed.** Besides your Crafty panel and the optional stats, CraftyCtrl only goes online for two things you start yourself: adding a player to the whitelist, operators or bans of an online-mode Java server looks the name up at Mojang to get the account's ID, and the **Create server** screen loads the list of server versions from Crafty's download catalog. Neither sends your panel address or login. The README's **Usage stats** section now also mentions the countdown and backup-type details that were already listed in the 2.4.4 notes.

## [2.4.5] - 2026-10-19

### Changed

- **New app icon, matching the rest of the Ctrl series.** The icon is now the same dark keycap as the other Ctrl apps, with a green pixel-art pickaxe in the style of the game, with a darker green handle on its screen. The themed (monochrome) icon on Android 13+ home screens uses the same design.
- **All Ctrl apps in the README.** The README's Ctrl series table now lists all 14 apps. New in the table: [ArrCtrl](https://github.com/VoidedKN0X/ArrCtrl) (Radarr, Sonarr, Prowlarr, Bazarr, qBittorrent, autobrr and Cleanuparr in one app), [PaperCtrl](https://github.com/VoidedKN0X/PaperCtrl) (scan and browse documents on Paperless-ngx), [ProxCtrl](https://github.com/VoidedKN0X/ProxCtrl) (manage your Proxmox VE server) and [TrueCtrl](https://github.com/VoidedKN0X/TrueCtrl) (monitor and manage your TrueNAS server). Every app in the table is also in the [CtrlF-Droid repo](https://voidedkn0x.github.io/CtrlF-Droid/) for automatic updates.

## [2.4.4] - 2026-10-19

### New
- **Optional anonymous usage stats.** After you sign in, CraftyCtrl asks once whether you'd like to share anonymous usage stats. Nothing is sent unless you tap **Share stats**, and you can switch it on or off any time in **Settings → Usage stats**.
- **What's shared:** which screens you open (for example "servers", "server" or "settings", never which server or file), whether you start, stop, restart or kill a server (and whether you used a countdown), opening the console, starting a backup, whether you signed in with an API key or a password, the app version, Android version, phone model, language, phone or tablet, and your theme setting.
- **What's never shared:** your panel address, username, password or API key, server names, player names, console output or commands, file names, or any ID that follows you between sessions. Each session gets a new random ID, and stats from before and after you switch them off and on again aren't linked.
- **Where it goes:** to VKNXWorks' own self-hosted server (Aptabase), not to Google or any analytics company. Builds you make from source can't send stats at all, and the setting doesn't appear in them.

### Changed
- **PrintCtrl in the Ctrl series list.** The README's table of Ctrl apps now includes [PrintCtrl](https://github.com/VoidedKN0X/PrintCtrl), the app for Bambu Lab printers through a self-hosted Bambuddy server, and Spoolman spools.
- The README has a new **Usage stats** section listing exactly what's collected.

## [2.4.3] - 2026-10-18

### Security
- **The lock screen now covers everything.** Before, a dialog, menu or sheet that was open when the app locked (for example a delete confirmation or a rename box) stayed on top of the lock screen and could still be used without the PIN. The lock screen now sits above all of them.
- A wrong-PIN lockout is now checked against the saved lockout itself rather than the countdown on screen, so a PIN can't slip through in the moment before the countdown appears.
- Uploaded file names are cleaned up further: names made only of dots, trailing dots and spaces (which Windows servers drop, turning a name like `.. .` into `..`), colons (drive letters and hidden data streams on Windows) and invisible text-direction characters are removed or replaced.
- Console commands now have every control character removed, including the less common line breaks (vertical tab, form feed and others), so nothing can start a second command or send terminal escape codes.
- File paths are always built from the folder you opened and the item's own name, never taken from the server's reply as-is, so a bad reply can't make rename, delete or the plugin and mod manager act on a file somewhere else.
- New files and folders, renames and uploads only happen inside the server's own folder, and a new name can't contain `/`, `\` or `..`. (To move an item, use Move.)

## [2.4.2] - 2026-10-17

### Security
- **Wrong-PIN lockout can't be skipped by changing the clock.** The wait after too many wrong PINs now runs on the phone's uptime clock, so setting the date or time forward no longer ends it early. It still carries on after a restart.
- Every PIN attempt is counted before it's checked, so closing the app right after a wrong PIN no longer resets the count.
- While the app is locked, the screens underneath are hidden from screen readers and other accessibility services.
- **Notifications on the lock screen:** when your phone hides sensitive notification content, server alerts show only "A server needs attention" and the alerts notification shows no server names, player counts or errors. Unlock to see details.
- The **Turn off** button on the alerts notification needs the phone unlocked first.
- Uploaded files keep only their own name. A file whose name (as given by the app it came from) contains a folder path like `../plugins/` can no longer land outside the folder you chose.
- File and folder names from the server that contain `/`, `\`, `.` / `..` or control characters are left out of the file list, and move, rename, delete and extract refuse paths that step out of the server's folder with `..`.
- Console commands are always sent as a single line, so a player name or message taken from the server can't sneak in a second command.
- **Server settings** (server.properties) always blocks screenshots and screen recording, like sign-in and the file editor, because RCON and management passwords can be revealed there.
- The API key, password and 2FA code typed on the sign-in screen are no longer kept in Android's saved screen state.
- Unencrypted HTTP is now switched off in the app's manifest too (it was already refused at sign-in).

### Fixed
- Tapping Back (or a list item) twice quickly during a screen change could close one screen too many and leave a black screen. Repeat taps during a transition are now ignored, and the server list is never closed.

## [2.4.1] - 2026-10-16

### Security
- **Hide content in screenshots & recents** (Settings → Privacy, on by default) blocks screenshots and screen recording. Sign-in and the file editor are always hidden, and the Recents card never shows a snapshot of the app.
- Fingerprint/face unlock now needs a strong (class 3) biometric and is backed by a Keystore key that only works after a real match. If fingerprints or faces change, unlock with your PIN and turn it on again.
- New PINs need at least 6 digits. Existing shorter PINs keep working until you change them.
- Copied diagnostics and console lines are marked as sensitive, so Android hides them from clipboard previews.
- Nothing is included in cloud backups or device-to-device transfers.
- Builds are never published signed with the debug key.

## [2.4.0] - 2026-10-16

### Changed
- **Server pages use the tab island too:** Overview, Console, Stats, Files, Backups and Schedules are now in the same floating frosted-glass island as the home screen, at the bottom instead of a tab row at the top. It steps aside while the keyboard is open, so the console's command field stays in view.

## [2.3.2] - 2026-10-16

### Changed
- The Servers header has a single ⋮ button, styled like the other tonal buttons, holding Broadcast, Settings and Sign out.

## [2.3.1] - 2026-10-16

### Fixed
- Text and icons on the Servers and Host tabs (including the ⋮ menu button) were black in dark mode. They now follow the theme: light in dark mode, dark in light mode.

## [2.3.0] - 2026-10-16

### Changed
- **Floating tab island:** the home screen's Servers / Host tabs are now a frosted-glass island floating above the content, like in SeerrCtrl and JellyCtrl. The list scrolls underneath it and blurs, and a selection bubble springs between tabs.
- Updated to the same Kotlin and Jetpack Compose versions as the other Ctrl apps.

## [2.2.0] - 2026-10-16

### Changed
- **Same layout as the other Ctrl apps.**
  - The home screen has bottom tabs: **Servers** and the new **Host** tab, which shows CPU, memory and disk meters plus servers running and players online.
  - Compact headers with an icon tile, plus quick buttons for broadcast and settings.
  - Servers show as rounded cards with CPU, memory and players.
  - The server page groups status and power, players, details and the Manage pages into cards, and uses standard Material tabs.
  - Stats charts sit in cards.
  - Settings has a large collapsing title, and its options are rows with icons, switches and segmented buttons.

## [2.1.0] - 2026-10-16

### Changed
- **Matches the other Ctrl apps' theme:** Material You colours by default, with CraftyCtrl's blue as the fallback; System / Light / Dark; the system font; and the same rounded shapes.
- **Settings → Appearance** now has Theme, **Material You colours** and **Pure black** (true black backgrounds in dark mode). The accent colour picker is gone.
- Server status colours (running, starting, crashed, stopped) are tuned separately for light and dark mode.

## [2.0.1] - 2026-10-15

### Changed
- **New icon:** the server rack in a blocky pixel style with a small pixel pickaxe. Android's themed (monochrome) icons use the same mark.

## [2.0.0] - 2026-10-15

### Changed
- **New package name: `com.vknxworks.craftyctrl`** (was `com.vknxworks.craftyremote`), to match the CraftyCtrl name.

### Upgrading
Android sees this as a new app, so it won't update over Crafty Remote or CraftyCtrl 1.x. Uninstall the old app, install this one, then sign in again and set your PIN, theme and alerts again.

## [1.6.0] - 2026-10-15

### Changed
- **Requires Android 13 or newer** (was Android 8). Code paths that only existed for older Android versions were removed.
- Confirming a stop, restart or kill now always accepts your phone's PIN, pattern or password as well as fingerprint or face.

## [1.5.1] - 2026-10-15

### Changed
- **Crafty Remote is now CraftyCtrl.** The new name shows on the home screen, sign-in and lock screens. It installs over earlier versions and keeps your sign-in and settings.

## [1.5.0] - 2026-10-15

### New
- **Plugins & mods** (server → Manage): see every plugin and mod, turn them on or off (the jar is renamed to `.jar.disabled`), remove them, and upload new jars.
- **Logs** (server → Manage): browse the logs folder, open `latest.log` or older logs, search them, filter to warnings or errors, and long-press a line to copy it. Compressed `.gz` logs are listed but can't be opened in the app.
- **Console upgrades:** search, Warnings/Errors filters, long-press any line to copy it, and online player names offered as you type a command.
- **Warned restarts and stops:** choose Now, 1, 5 or 10 minutes. Players get chat countdown warnings (with an optional reason), and a banner on the server page lets you cancel. Keep the app open until it finishes.
- **Broadcast:** the megaphone on the Servers screen sends one chat message to every running server.
- **Fingerprint / face confirmation** for stopping, restarting, killing, deleting, restoring and updating a server. Your phone's PIN or pattern also works. Phones without a screen lock only get the normal confirmation.

### Changed
- **More colour:** on Android 12+ the app now uses your wallpaper's Material You palette by default, for buttons, switches, tabs, chips, bars and charts. The fixed accents tint the app in the same way. Running servers always show a green dot.

## [1.4.1] - 2026-10-15

### New
- **Light mode.** The minimal look now comes in light too: a warm off-white background with near-black text.
- **Theme setting** in Settings → Appearance: Follow system (the default), Light or Dark. The status and navigation bar icons follow the app's choice.

## [1.4.0] - 2026-10-15

### Changed
- **New minimal look.** A quiet near-black theme with off-white text, the Geist typeface (Geist Mono for numbers), thin divider lines instead of cards, and underlined text tabs.
- **Servers screen:** host CPU, memory and disk as large numbers with thin bars; each server is one line with a status dot, version and port, player count, and CPU, RAM and uptime while it runs.
- **Server overview:** status and uptime, CPU, memory and world size as large numbers, a single Start button when stopped (Restart / Stop / Kill when running), online players as small chips, and a short details list above the Manage pages.
- **Stats:** each chart is a single thin line with min, average and max underneath.
- **Accent colour** in Settings → Appearance: green, blue, amber, purple, or your wallpaper's colour (Android 12+). Colour is only used for server status and the players chart.

## [1.3.1] - 2026-10-14

### Changed
- Alerts now only notify when a server stops or crashes. Player-join and backup alerts are gone, along with their notification categories in Android's settings.

## [1.3.0] - 2026-10-14

### New
- **Server settings.** Every `server.properties` setting for Java and Bedrock, grouped (gameplay, players, world, performance, network, resource packs, RCON/query/management, advanced) with switches, number fields, dropdowns and hidden passwords. Search by name or key. Settings your file has that the app doesn't know show under **Other**, and ones missing from your file show their default. Saving only changes what you edited and keeps comments and order; if the server is running you can restart it straight from the confirmation.
- **Players & bans.** Whitelist (allowlist on Bedrock), operators, banned players and banned IPs, with a switch to turn the whitelist on or off. While the server runs, changes go through the console and apply at once; while it's stopped, the app edits the list files directly (looking up the player's UUID).
- **Server options.** Crafty's own settings for a server: name, start with Crafty (and delay), crash detection, memory (min/max), stop command, shutdown timeout, the address and port Crafty checks, status page and player counting, log cleanup, update URL and the full start command.
- **Restore a backup.** **Restore a backup…** on each backup profile. Pick or type the archive, choose in place or a clean restore, and type RESTORE to confirm. The server is stopped first.
- **Run a schedule now** with the ▶ button on each schedule.
- **Extract .zip files** from a file's ⋮ menu in the Files tab.
- **Update server software** and **Clone server** in the server's ⋮ menu.
- **Backup alerts.** A notification when a backup finishes or fails (Settings → Server alerts → "A backup finishes or fails", on by default). Backup start isn't notified.
- Backup profiles show the result of their last run when Crafty reports it.

### Changed
- The server's Overview tab has a **Manage** section, and the ⋮ menu lists all the management pages.

## [1.2.1] - 2026-10-14

### Fixed
- New Java servers still wouldn't start from the app. The EULA file the app wrote had a comment line above `eula=true`; Minecraft accepts that, but Crafty only reads the first line, so it kept treating the EULA as not accepted. The app now writes exactly `eula=true`, like Crafty's web panel does, and checks it the same way Crafty does. Servers created with 1.1.1–1.2.0 are fixed the next time you press **Start** (accept the EULA prompt).

## [1.2.0] - 2026-10-14

### New
- **Delete a server.** On a server's page, open the **⋮** menu → **Delete server**. To confirm, you type the server's name. A running server is stopped first.
  - **Also delete its files** (on by default) removes the server folder with its world, configs and jar. Turn it off to only remove the server from Crafty and keep the files on disk.
- The diagnostics view moved into the same **⋮** menu.

## [1.1.1] - 2026-10-14

### Fixed
- New Java servers created in the app wouldn't start, because the Minecraft EULA you accepted in the form was never written to the server. The app now writes `eula=true` to `eula.txt` before starting it.
- Pressing **Start** on any Java server whose EULA isn't accepted now asks you to accept it (and shows a link to read it), instead of silently doing nothing.

## [1.1.0] - 2026-10-14

### New
- **Create servers from the app.** Tap **New server** on the Servers screen to set up a Java or Bedrock server:
  - Java: pick the server software (Vanilla, Paper, Purpur, Fabric, …) and version from Crafty's download list, and set memory and port.
  - Bedrock: Crafty downloads the official Bedrock server.
  - A free port is suggested automatically, and names or ports already in use are flagged.
  - The app waits while Crafty downloads the server files, then starts the server if you choose to, and opens its page.
  - Requires accepting the Minecraft EULA, and an account or API key allowed to create servers in Crafty.

## [1.0.0] - 2026-10-14

First release of Crafty Remote, an Android app for managing a Crafty Controller 4 panel.

### Servers
- Server list with live status, CPU, memory and player gauges, plus a host card with CPU, RAM and disk usage of the Crafty machine.
- Server screen with Overview, Console, Stats, Files, Backups and Schedules tabs.
- Power controls: start, restart, stop and kill, with confirmation for anything disruptive.
- Live console with coloured warnings and errors, quick commands and command history.
- Stats tab with CPU, memory and player graphs from Crafty's history (1 h / 6 h / 24 h / all).
- Server version from Crafty, its metrics, the console log or the jar name; fields Crafty can't report are hidden instead of shown empty.

### Players
- Tap a player for actions: message, game mode, op/deop, whitelist (allowlist on Bedrock), kick, ban (Java), clear inventory and kill.
- Manage a player by name for servers that don't share player names.

### Files
- Browse server folders and edit text files with an in-app editor.
- Create files and folders, upload files (chunked, with progress), rename, move, copy text files and delete.

### Backups and schedules
- Backup profiles with settings editing and "Back up now".
- Create, edit, enable/disable and delete schedules: start, stop, restart, backup or console command, repeating, daily at a time, or cron.
- Each backup shows and edits its own backup schedules.
- Works around Crafty's broken "list schedules" endpoint.

### Security and alerts
- Sign in with an API key or username, password and 2FA; the token is stored encrypted with the Android Keystore.
- App lock with PIN and optional fingerprint or face unlock, with a timed lockout after wrong PINs.
- Background alerts for player joins and for servers stopping or crashing, with adjustable check interval.

### Look and feel
- Material You colours from your wallpaper (Android 12+), rounded modern layout, ring gauges and smooth transitions.
- Adjustable live refresh for open screens (1–10 s).
- Diagnostics view (bug icon) that shows Crafty's raw replies for troubleshooting.
