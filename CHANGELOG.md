# Changelog

To publish a new version: bump `versionCode` and `versionName` in `app/build.gradle.kts`, add a section here, and push to `main`. Pushes without a version bump only build; they don't make a release.

## v1.20.12 (2027-01-01)

Checked before this release was published, with a made-up Seerr server, with builds shrunk like the released one, and without a crash. **On a Samsung Galaxy S9:** updated from 1.20.11 with the app lock on, where a wrong PIN was refused and the right one opened the app. **On an Android emulator:** the filters under "Discover", in six text sizes on its side and in three upright: opened, an entry tapped, scrolled to its last line and closed with Back. Also there, each read from what the server received: a user for the mail server, which was empty before, Tautulli's address and port, and a new Sonarr server, tested and saved; and a Radarr server from an older Seerr, saved with a new name, and with one of its missing switches turned on. Not tried: a real Seerr server and a real fingerprint.

### Fixed
- **Settings that are still empty on the server can be filled in.** Seerr leaves some out of its answer as long as nothing is there, such as the user and password of the mail server, or the user of ntfy. SeerrCtrl didn't show those, or only as text you couldn't change. The port and the other fields for Tautulli stay a number or a text now when they were empty.
- **A new Sonarr server can be added.** SeerrCtrl sent an empty language profile with it, which Seerr refuses.
- A Radarr or Sonarr server that was set up with an older Seerr shows the switches that came later: the scan, no search on adding, and tags with the user's name. One is only sent when you touch it.
- Four settings of the notifications have a readable name: the role ID, the language, the recipient's language and the public logo.
- In the light theme, a switch that is on is easier to see: it has a darker colour.
- **A panel that fills almost the whole screen reacts to taps.** In two of the Ctrl apps, such a panel took no tap and didn't close with Back, with the phone on its side or with large text. SeerrCtrl has the same kind of panel; a narrow strip above it stays free now.

## v1.20.11 (2026-12-31)

Checked before this release was published, with a made-up Seerr server that refuses a port sent as text, test builds shrunk like the released ones, and without a crash. **On a Samsung Galaxy S9:** in the settings of a Radarr server, tag IDs typed one key after another (1,2 arrived as 1 and 2; 1.20.10 sent 12), the port emptied and typed again, the other text fields without the API key, and every switch, all saved and still there after a restart; the same for the network settings, the Jellyfin connection, and a user's name and email; the sliders of the filters dragged from the edge, which closed the filters before; and the update from 1.20.10 with the app lock on, where the PIN and the sign-in stayed, a wrong PIN, another PIN, the lock off and on again, and the lock page on its side in German with the largest text. **On an Android emulator:** tag IDs and the port too; Save with an empty port, which sends nothing; a letter typed in a number field, which isn't taken; a timeout, a number below zero and a limit for requests, set and taken away again; a proxy's user name and password; the API key of a Radarr server; the lowest field of the pages of the settings, of the filters and of the questions, with the keyboard open, upright, and on its side also with the largest text; and SeerrCtrl's own settings saved to a file and restored. **Not tried:** a real Seerr server.

### Fixed
- **Several tag IDs typed for a Radarr or Sonarr server were saved as one. Please look at the tag IDs of each server once.** The comma disappeared while you typed, so that 1,2 was saved as 12. This was so in every version since 1.0.0, for "Tag IDs" and "Anime tag IDs". SeerrCtrl can't tell which ones went wrong; those that weren't changed in SeerrCtrl aren't affected.
- **A number in the server's settings, such as a port, can be emptied and typed again.** The keyboard closed as soon as the field was empty, and what you typed next was sent as text instead of a number. Also since 1.0.0. Now a number that is missing is marked, and nothing can be saved until it is there. A letter no longer empties the field.
- **Addresses and codes in the settings stay as you type them.** The phone's keyboard could correct them like words: on a Galaxy S9 it changed the end of an email address.
- "Bypass proxy for addresses" can be read. It was hidden like a password.
- **The lowest fields of the settings can be read while you type in them.** In a user's settings and in the server's settings, such as those of Radarr, they were hidden by the keyboard.
- **Typing in the settings on a phone on its side.** In a user's settings nothing of the field was left above the keyboard. The title and the tabs make way now while the keyboard is open.
- **Searching on a phone on its side.** The search field stood partly behind the keyboard. The page's title makes way now while the keyboard is open.
- **The sliders in the filters can be moved from the edge.** With Android's Back gesture on, dragging the left handle of Runtime or TMDB rating closed the filters.
- With the keyboard open on a phone on its side, the buttons of a question come right after its field, one swipe away. They stood behind the keyboard.

## v1.20.10 (2026-12-30)

Checked before this release was published, with a made-up Seerr server and test builds shrunk like the released ones. **On a Samsung Galaxy S9:** a newer session that came while the lock went off, in test copies that wait six seconds there (1.20.9 lost the sign-in, 1.20.10 kept it); a phone where 1.20.9 had lost it, updated to 1.20.10, where it asked to sign in again, and signing in worked. **On the S9 and an Android emulator:** the update from 1.20.9 with the app lock on, where the PIN and the sign-in stayed; a wrong PIN; the lock off and on again; and notifications off and on with the lock on, each with a restart. In those sessions the phone's log had no crash of SeerrCtrl. **Not tried:** a real Seerr server.

### Fixed
- **Turning the app lock off could sign you out, if you had SeerrCtrl's notifications off.** If Seerr gave SeerrCtrl a newer session in the moment the lock went off, it was saved with the lock's key, which is deleted right after. From the next start on, SeerrCtrl still looked signed in, but your name was gone and Seerr refused what it asked for. It takes a rare moment; it was seen in a test copy that waits there on purpose. Now nothing is saved with that key any more once the lock is being turned off.
- If it did happen to you, SeerrCtrl now says that the sign-in can't be read and lets you sign in again.

## v1.20.9 (2026-12-30)

Checked before this release was published, with a made-up Seerr server, test builds shrunk like the released ones, and without a crash. **On a Samsung Galaxy S9 and an Android emulator:** another filter, pulling down and three filters quickly while the requests and the issues still load (1.20.8 showed the fault on both); the questions before deleting a slider and an override rule cancelled, left with Back and with a tap beside them, seen with the phone turned, and confirmed with two quick taps, which sent one request; the same for "Reset"; the search in the list of users typed on while it loads; a pending request swiped; and with the phone on its side, with normal and the largest text, the last of a person's requests reached and deleted, and "Save password" reached and tapped. **On the S9 only:** the place in the lists after opening a film and after turning; several requests picked and approved together; a page opened on its side, then the app started again on its side; signing out and in again on its side; the API key shown, copied, made new, refused and answered without a key; Search on its side with a list; the filters, a film, a series and the question for a request with the largest text; the lock page on its side in English, German and Dutch; and last the update from 1.20.8 with the app lock on, where the PIN and the sign-in stayed. The pages, sheets and questions were also measured in German and French with the largest text on the emulator, in a test build that wasn't shrunk. **Not tried:** a real Seerr server.

### Fixed
- **Another filter, or pulling down, while the requests or issues still load gives the list you asked for.** Before, the page stayed on "The coroutine scope left the composition" and the new list was never asked for.
- **"Reset" of the sliders on Discover asks first.** One tap put them all back at once and removed the ones you made. Deleting a slider of your own and deleting an override rule ask first too.
- **With large text, nothing gets squeezed or cut off any more on these pages.** "Edit" on a film's page and the name of a season in the request question stood one letter per line, "Save" in the server's settings had no room for its word, and the tabs of a person's settings were cut off. The tabs can now be swiped sideways.
- **With the phone on its side, a person's requests can be seen on their page.** The profile and the filters filled the whole screen, and the page didn't scroll.
- **With the phone on its side, "Save password" in a person's settings can be reached.** That page didn't scroll either.
- **With the phone on its side and large text, Search shows more than its search field.** The hint in the field took the whole height.
- With large text, these are now shown in full too: how available a film or series is, the titles of pages and sections, the facts on a film's page, "View collection", the state of an issue, who asked for a request and when, "Apply" in the filters, and the names of settings.

## v1.20.8 (2026-12-29)

Checked before this release was published, with a made-up Seerr server, test builds shrunk like the released ones, and without a crash, on a Samsung Galaxy S9: the phone turned with a page open, with typed text, with a question or the request sheet open, twenty times quickly, and while a page slides open or shut; the place in a list and the text in Search after turning and going back; Back with the list beside the page; opened by a shared link and by a notification, upright and on its side; ended by Android with a page open; signing out and in again on its side. The API key hidden, shown and copied; the question before a new key confirmed, cancelled, and tapped twice quickly; a new key refused, answered without a key, and made while something was typed, while the phone was turned and after the page was left. Importing users, permissions and the request sheet with large text, to their last row; the app locked while the question was open; the lock page on its side in English, German and Dutch; the line about privacy in four languages with large text; and last the update from 1.20.7 with the app lock on, where the PIN and the sign-in stayed. Light and dark, and the page for settings that can't be read, were seen in a test build that wasn't shrunk. **Not tried:** a real Seerr server, and an Android emulator.

### Fixed
- **Turning the phone keeps the open page**, with what you typed on it. On phones that are wide enough on their side, SeerrCtrl went back to its first page and what wasn't saved was gone.
- **"Regenerate API key" asks first.** One tap made a new key at once, and every app that uses the old one, SeerrCtrl on another phone too, stopped working until it got the new one.
- **What you typed on that page and didn't save stays when a new key is made.** It was gone without a word.
- **Seerr's API key can be copied** with a button beside it. It's still hidden until you tap the eye, and Android's preview of what you copied doesn't show it.

### Changed
- The line about privacy in the settings also names Gravatar and Plex, which SeerrCtrl asks for profile pictures if you turn those on.

## v1.20.7 (2026-12-28)

Checked before this release was published, with a made-up Seerr server that follows Seerr's own code, test builds shrunk like the released ones, and without a crash. **On a Samsung Galaxy S9 and an Android emulator:** opening the page of the media server at an older Seerr switched every library off with 1.20.6 (seen on the emulator) and sends nothing now; one library on and off, the last ones off, "Sync libraries", a refusal, and a list that can't be read; the general settings, the settings for users, the media server's connection and a Radarr server saved, which that server refused from 1.20.6 and took now, with a library that was switched on elsewhere still on; an empty answer and a web page in place of Seerr's; the logs; swiping requests slowly, quickly, held, moved back, refused, without an answer and scrolled out of sight (on the S9, 1.20.6 sent a quick swipe twice and before the finger was lifted); a comment, a reply, a schedule and an override rule refused, then taken; and a message with the keyboard open, also in German with the largest text. **On the S9 only:** that message with the phone on its side; taps on the page while a message was up; a refusal under "Manage", also in German with the largest text; permissions for two users, the same and different; a slider refused, then taken; and last the update from 1.20.6 with the app lock on, where the PIN and the sign-in stayed. **Not tried:** a real Seerr server; "Set up Seerr's webhook" with a webhook that can't be read, and a Sonarr server (the form is Radarr's), were only read.

### Fixed
- **Opening the page of your media server no longer switches its libraries off.** On a Seerr older than 3.5, asking for the list of libraries switches off every library that isn't named, and SeerrCtrl asked for it each time that page opened. **If your Seerr is older than 3.5, or was when you opened that page: look in Seerr's settings whether all your libraries are still on.** Found by reading Seerr's code. Now the list is only read, a switch changes one library, and "Sync libraries" keeps those that are on. When the list can't be read, the page says so and nothing is sent.
- "Save connection" no longer puts the libraries back to how they were when the page opened.
- **The general settings, the settings for users, your media server's connection and the Radarr and Sonarr servers are saved without the fields that Seerr refuses.** With those fields in it, Seerr refuses the whole form as "read-only". Found by reading Seerr's code.
- **A swipe on a request approves or declines it once, and only after you lift your finger.** While you hold the card, you can still move it back. Before, it was sent while your finger was still on the card, so moving it back didn't help, and a quick swipe sent it twice.
- **An empty answer, or a web page in place of Seerr's answer, no longer counts as "no permissions" or "no settings".** On a user's permissions and in the settings, "Save" would then have sent that back. Now the page says that the answer couldn't be read. "Set up Seerr's webhook" also stops when the current one can't be read. Found by reading the code.
- The page with Seerr's logs is no longer empty. SeerrCtrl expected them in another form than Seerr sends.
- **When Seerr refuses something you do under "Manage", the reason is shown on that sheet.** Before, it appeared behind it and couldn't be seen.
- With the keyboard open, a message like "couldn't be sent" on a page is shown above it. It was hidden behind the keyboard.
- "Marked as available", "User deleted" and the like are shown again after the sheet or page closed. They went away together with it. Found by reading the code.
- **Permissions for several users start from what they have now.** Before, everything was unticked, so ticking one permission took all their others away. When their permissions differ, SeerrCtrl says so and only saves after you tick that yours replace them.
- Seerr's owner and yourself can no longer be selected there: Seerr left them out without saying so.
- **What you typed stays when Seerr refuses it:** a changed comment, a new slider, a job's schedule, an override rule, permissions for several users. Their windows closed before Seerr answered; now they stay open and show the reason.
- What you type in an issue while your comment before it is being sent stays in the field.
- After a request, its window closes at once. It stayed open for four seconds, with the message behind it.

## v1.20.6 (2026-12-27)

Checked before this release was published, with a made-up Seerr server. On a Samsung Galaxy S9 with a build like the released one: updated from 1.20.5 with the app lock on, the PIN and the sign-in were kept, also after a restart, and a wrong PIN was refused; a page in between that answers "401" (a proxy's, a gateway's) signed 1.20.5 out and this version not, also after a new start; when Seerr only said that something isn't allowed, SeerrCtrl asked once whether the sign-in still holds and stayed signed in; when Seerr itself ended the session, the sign-in screen came once, with the server's address filled in; the app lock turned off and on again, and "Forgot PIN?" logged out and removed it. On an Android emulator: a sign-in that Seerr refused in the background led to one request and one notification, and to none in three more checks; after signing in again the checks went on, and a proxy's page didn't stop them; on a Wi-Fi without internet SeerrCtrl still checked, while 1.20.5 waited; the settings saved to a file after Android had ended SeerrCtrl behind the page for choosing it, and an earlier file left as it was when the settings couldn't be read; the calendar and the sign-in page after a change of language. **Not tried:** a real Seerr server, whether a real Seerr sends a new cookie together with a refusal, and the busy secure storage while the lock is turned off.

### Fixed
- **A proxy, a VPN or a hotel's Wi-Fi that answers "401" no longer signs you out.** SeerrCtrl took that for Seerr's answer and deleted the sign-in. And when Seerr did end your session, the app only said that you don't have permission. Now it asks Seerr whether you're still signed in, and only its own no takes you to the sign-in screen.
- **A sign-in that Seerr refused is no longer sent again by the background check.** It asked with the ended session every 15 minutes. Now it stops until you sign in again. A page from something in between (a proxy, a hotel's network) isn't taken for that; then it goes on trying. A notification says that notifications have stopped.
- **Checks in the background also run while your internet is down.** On a Wi-Fi without internet they waited, also when Seerr was right there at home.
- After you changed the language, "My requests", "All requests" and "Watchlist" in the calendar and the ways to sign in stayed in the old one until SeerrCtrl was started again.
- When the app lock is turned off while the phone's secure storage is busy, the saved sign-in could stay locked with a key that was then deleted, so that you had to sign in again. Found by reading the code. Now the lock stays on and says so.

## v1.20.5 (2026-12-26)

Checked before this release was published, with a made-up Seerr server. On a Samsung Galaxy S9 with a build like the released one: updated from 1.20.4 with the app lock on, the PIN and the sign-in were kept and a wrong PIN was refused; a request after a short pause, at a server that closes unused connections (1.20.4: it never arrived; now: it arrived once), and one without an answer (sent once, with the new message); on the PIN pages a wrong and a too easy PIN, Cancel, Back while the PIN was checked and saved, a new PIN, and the keys staying in their place; the lock off and on again with a restart after each, "Forgot PIN?" (the server's address stays filled in), and the five main pages. On an Android emulator, with its pretend fingerprint reader: turning on fingerprint unlock (the PIN first), opening with the finger, a finger that isn't known, Cancel, the app locking while Android's question is open, another finger added on the phone (the PIN is needed again), "Forgot PIN?" with a phone screen lock, approving and declining a request after a short pause, and the PIN pages in German, French and Dutch, with large text and sideways. Not tried: a real Seerr server, a real finger, and locking in the very moment a PIN is checked (that part was checked with unit tests).

### Changed
- **Turning on fingerprint unlock asks for your PIN first.** That way nobody can add their own finger while the app happens to be open. If it is on already, nothing changes.

### Fixed
- **A change after a short pause no longer fails.** When Seerr is reached directly, it ends a connection after a few seconds without use. A request, approval or deletion sent just after that could end in "it isn't known whether this was done", although the server was there and never got it. Changes now get their own connection, and still go out only once.
- "Not known if it was done" now comes first in the message after a change without an answer, so that it isn't cut off.
- "Forgot PIN?" says that your server's address stays filled in.
- If SeerrCtrl locked in the very moment your PIN was being checked to change it or to turn the lock off, the lock page stayed in front, but your saved sign-in was readable to the app behind it. Found by reading the code. It stays locked now.
- Turning the lock off is refused when the app locks at that same moment, so that nothing it protects can get lost.
- Back and Cancel no longer leave a PIN page while your PIN is being checked or saved. The page says "Saving…" meanwhile.
- The PIN keys no longer move when a longer message comes or goes.

## v1.20.4 (2026-12-25)

Checked before this release was published, on a Samsung Galaxy S9 with a made-up Seerr server. With a server that takes a change and then closes the connection without an answer, one tap on "Request" in 1.20.3 reached the server six times; in this version once, and SeerrCtrl said that it isn't known whether it was done. When the server sent the request on to another address, or a web page answered instead, SeerrCtrl said so. A build like the released one, updated from 1.20.3 with the app lock on: the PIN and the sign-in were kept, also after a restart, and a wrong PIN was refused; on its own, the lock turned on, off and on again. A test build with a made-up confirmation instead of the phone's screen lock: with a damaged lock file the PIN still worked; with both copies of the settings damaged SeerrCtrl said so and waited; Try again brought everything back once the files could be read, and Start over went on with the standard settings and the same sign-in, the damaged files put aside; both times SeerrCtrl opened again by itself and asked for the PIN. "Forgot PIN?" logged out and removed the lock; the server's address stays filled in. Not tried on a phone: a damaged sign-in, turning the lock off or signing out with full storage, both copies of the lock file damaged, approving from a notification while the settings can't be read, "Forgot PIN?" with something that can't be deleted, secure storage that only doesn't answer for a moment, and the fingerprint with this version.

### Fixed
- **A change is sent to the server once.** When the connection ended before the answer, SeerrCtrl could send the same change again by itself. It now says that no answer came and that the change may have been made, so you can check first.
- A web page that something in between sends, such as a proxy's sign-in page, is no longer taken as the server's answer to a change. Before, a deleted item could disappear from the list although the server never got the request.
- **Damaged settings or a damaged sign-in no longer count as none.** Android reads such a file as an empty one, so SeerrCtrl could look signed out or go back to the standard settings without a word, and the next change replaced your own. The settings and the sign-in are now saved in two places with a checksum. If one is damaged, the other counts. If both are, SeerrCtrl says so, changes nothing, and lets you try again or start over. Until then nothing is checked in the background, and requests can't be approved from a notification.
- When you sign out and the sign-in can't be deleted from the phone, usually because its storage is full, SeerrCtrl says so. Before, it came back at the next start without a word.
- **A change that Seerr sends on to another address is no longer taken for done.** Approving or deleting a request was then answered with "ok" although nothing had happened. SeerrCtrl now says that it wasn't carried out.

### Security
- **The app lock only goes off once that is saved.** On a phone with full storage, turning it off could delete its keys although "off" wasn't saved, and at the next start no PIN opened the lock any more. Now the lock stays on, your PIN keeps working, and SeerrCtrl says so.
- **A damaged lock file no longer opens the app.** Android reads such a file as an empty one, so SeerrCtrl took it for "no app lock". The lock is now saved in two places with a checksum. If one is damaged, the other counts and your PIN keeps working. If both are, the app stays locked.

## v1.20.3 (2026-12-24)

Checked before this release was published, on a Samsung Galaxy S9 with a made-up Seerr server. A build like the released one, updated from 1.20.2 with the app lock on: the PIN and the sign-in were kept, also after a restart, and a wrong PIN was refused. Test builds with made-up failures of the secure keys and a made-up fingerprint: with the secure storage failing at the start, 1.20.2 showed the set-up page instead of the lock screen, and this version shows the lock screen; with the key of the sign-in deleted, the sign-in on the phone stayed as it was saved, and a new one worked and was kept; with the PIN's key failing, the fingerprint opened the lock and a new PIN was chosen; with the fingerprint failing too, nothing was deleted, and the reset kept the server's address and settings; with notifications off it asked for a new sign-in, with notifications on the sign-in stayed. Not tried with SeerrCtrl: a phone that really lost its key, a real fingerprint, the reset with a real screen lock, a real Seerr server, and the new pages in Dutch, German and French.

### Fixed
- **The lock screen now shows whenever the app lock is on.** When the phone's secure storage couldn't open the saved sign-in at the start, SeerrCtrl took that for "not signed in" and showed the set-up page without asking for the PIN.
- **"Wrong PIN" for the right PIN after a phone update.** The PIN is checked with a key in the phone's secure hardware, and after a system update some phones can't use that key any more. SeerrCtrl now asks the hardware itself. If the key is lost, the lock screen says so, your fingerprint opens it, and you choose a PIN again. Without a fingerprint, the phone's screen lock lets you reset the lock and keep your server's address and settings. If the secure storage only didn't answer, it says that instead of counting a wrong try.
- **A saved sign-in that can't be opened is never thrown away.** It stays exactly as it was saved, and a page says what happened, with "Try again" and "Sign in again". When the secure storage answers again, SeerrCtrl goes on without a new sign-in.

### Security
- New keys for the PIN and the sign-in are no longer made in the separate security chip but in the phone's ordinary secure hardware, and a key that still works moves over by itself. This gives up some protection against someone who takes the phone apart, for keys that survive a phone update.
- The PIN's key is only replaced after the new copy was read back and opened, and nothing is deleted before that.

## v1.20.2 (2026-12-23)

Checked on a test phone (Galaxy S9, Android 16) with test builds of this version and a stand-in server: the update over 1.20.1 keeps the sign-in; the three tick rows with a real tap, before and after; the changed pages in light and dark, with large text and in English, German, French and Dutch. With Quick Connect waiting, the app no longer asks the server while it's off the screen, and after approving while away it signs in by itself on return. Plex sign-in and the library scan page got the same change but were not tried: they need a real Plex account or a running scan.

### Fixed
- **Signing in with Quick Connect or Plex** no longer asks the server while the app is off the screen. It asks again as soon as you come back, so it still goes on by itself after you approve in another app. The library scan page waits in the same way.
- **Ticking works on the whole row**, not just the small box: "self-signed certificate" on the set-up page and "all seasons" when requesting a show. While you select several requests, a tap on a request selects it.

## v1.20.1 (2026-12-23)

### Security
- "Forgot PIN?" now deletes your sign-in first and turns the app lock off last. Before, the lock went off first, and closing the app in the seconds after that could leave you signed in without a lock. If the app is closed halfway, it finishes at the next start, before showing anything.

## v1.20.0 (2026-12-22)

Checked on a phone against a stand-in Seerr server before this release was published: every tab in dark and light, large text, landscape and four languages, and the update from 1.19.2 while signed in.

### Added
- **Play in JellyCtrl**: an available movie on a Jellyfin server opens in JellyCtrl when that app is on the phone, instead of in the browser. Series, Plex and Emby keep opening the server's own page.
- **Tapping the tab you're already on** takes its page back to the top (bottom bar and side rail).

### Fixed
- **The tab bar is blurred again**: titles in the list could be read straight through it.
- **Counts on the Requests and Issues tabs no longer cover the icon.** The number sits at the icon's corner, or after the tab's name when the tab is selected; TalkBack reads it with the tab's name.
- **Turning the phone** (bar ↔ side rail) reset the tab you were on: lists jumped to the top and a search was started again. Tabs now stay as they were.
- After changing the app's language, request and availability labels and the search kinds could stay in the old language until the app was closed.
- Side rail labels no longer touch the rail's edge in landscape.

### Changed
- The selected tab's name shows whenever it fits.
- **A new server on plain HTTP** is only accepted when its address is on your own network (home, VPN); an internet address is refused with the reason. A server you saved earlier keeps working as it was.
- The keyboard is asked not to learn from what you type in the app.

### Security
- SeerrCtrl now has unit tests (permissions, shared links, reading the server's answers, push messages, the notified lists), and a release is only made when they pass, the app's permissions are exactly the documented ones, no library has a known vulnerability and the app doesn't log. Releases are signed with APK Signature Scheme v2 and v3 (same key).

## v1.19.2 (2026-12-15)

Checked on a phone with a debug build before this release was published, without a server: the setup screen in large text, landscape and Dutch, and coming back after Android closed the app. The other fixes are the same as in the Ctrl apps checked on the phone, and are checked here in the code (this app has no unit tests).

### Fixed
- **Opening the app from a notification, link, share or shortcut after Android had closed it in the background** could do nothing; the app now takes it. Rotating the screen no longer takes the same one twice.
- **Large text and larger display size:** every tab of the bottom bar stays whole and tappable. The selected tab's name shows only when it fits; the tab keeps its name for TalkBack either way.
- **Landscape:** screens keep clear of the navigation buttons and the camera cutout at the side of the screen; the background still runs edge to edge.
- **Password managers** no longer offer to save secrets that aren't your login (the API keys of connected services and other users' passwords).

## v1.19.1 (2026-12-15)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **The floating tab bar sits lower.** It is now 12 dp above the navigation bar instead of 28 dp, so it sits closer to the bottom edge and covers less of the screen. Everything that floats above it (buttons and pop-up messages) and the room left at the end of lists move down with it, so the gaps stay the same.

### Documentation
- README: the Ctrl series table now lists DiagCtrl, the new offline phone test and report app. Docs only; the app itself is unchanged.
- README: the Ctrl series table now lists AuthCtrl, the new offline two-factor authenticator (TOTP, HOTP, Steam, Yandex and mOTP codes in an encrypted vault, with Aegis-compatible backups). Docs only; the app itself is unchanged.

## v1.19.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **A hidden easter egg.** A title that is already requested now shows a "Pending"/"Requested" button. Tap it three times and Yoda has a word with you.

### Changed
- **System fonts only.** The app no longer bundles its own fonts: numbers, IDs and other fixed-width text now use your phone's built-in monospace font, and everything else uses the system font as before. The app is a little smaller too.

## v1.18.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **New look: Ctrl Tonal.** The background glows are gone. Every screen is built from deep, dark tones in one colour family (soft light ones in light mode), with cards as solid rounded blocks one tone above the background instead of glass.
- **Colours follow your wallpaper.** With "Colour from wallpaper" on (the default), the background, cards, text tones and accent all come from your wallpaper. Turn it off in Settings and the same tones are worked out from the app's own colour instead.
- **Buttons and the selected tab** use the accent: main buttons are filled with it, and the selected tab sits on a soft pill of a deeper accent tone instead of a white (or black) pill.
- **Tab bar** is more see-through over the screen content, in the new bar tone. "Reduce transparency" in Settings makes it solid.
- **Switches** are one solid accent colour when on (no more two-colour gradient).

## v1.17.0 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **New look: Ctrl Island.** Cards and settings lists now sit in frosted-glass islands with rounded corners and a thin edge, over a true-black (or light) background with soft glows in two colours. Text inside cards keeps clear of the edges.
- **New app icon.** A drawn ticket on blue on a tile that follows your phone's theme: light in light mode, dark graphite in dark mode. With themed icons turned on, it takes your system colours like the other icons.
- **Reduce transparency** (Settings): turns the glass into solid panels and switches off the blur, if you find it easier to read or want to save a little battery.

### Changed
- **Colours from your wallpaper are now on by default.** The accent and the second glow colour come from your wallpaper (Material You). To keep the app's own sky blue, turn off "Colour from wallpaper" in Settings; if you had turned it off before, it stays off.
- **Switches** run from the accent into the second colour when on, the knob is white and springs across, and the phone gives a light tick when you flip one.
- **Tab bar**: the floating tab bar is glass with a thin edge, and the selected tab is a soft tint of the accent instead of a solid white (or black) pill.

## v1.16.3 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **More room inside the request cards and the log entries.** The poster, title and requester in the request cards, and the text in the server log entries, sat 10dp from the card's edge, closer than in the design. They now have 14dp on every side.

## v1.16.2 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text and icons are readable again.** The previous version made screen backgrounds see-through to show the glow, and on those screens text and icons without their own colour, such as screen titles, list names and top-bar icons, fell back to black on the dark background. They use the theme's text colour again.
- **No more bright blocks in lists.** Every row drew its glow past its own edges, so the rows stacked their glow on top of each other and the top of a list showed a bright, hard-edged block of colour. Each row now draws only its own part of the glow, so the glow looks the same as on the rest of the screen.
- **Labels above the big number are no longer cut off.** The first and last letters of the small labels at the top of the main card (for example the label on the left and the sort order on the right) were clipped by the card's rounded corners, left over from when the card had a box.
- **The number of requests waiting no longer shows a leading zero.** It said "00" or "03"; it now says "0" or "3".

## v1.16.1 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The glow on every screen.** Screens, top bars, tab rows and the lock screen used to paint a plain background over the accent glow, so it only showed on some screens, or only behind the status bar. They now draw the same glow, lined up with the rest of the app, so it looks the same everywhere and nothing shows through when a list scrolls under a top bar.
- **A softer status bar over pictures.** The layer behind the clock is now slightly see-through (92%), so over a backdrop or artwork it reads as a soft shade rather than a solid band, while text that scrolls under it stays hidden.

## v1.16.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **The status bar follows the theme.** The strip behind the clock and icons now shows the app's soft accent glow over its background instead of plain black (or white), and lists scroll softly under it instead of stopping at a hard edge.

## v1.15.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Your phone's own font.** All text now uses your phone's system font (Roboto, or the font your phone maker uses) instead of the bundled Instrument Sans, so the app matches the rest of your phone. Numbers and code keep JetBrains Mono. The app is a little smaller because it no longer carries its own font.
- **A floating tab bar.** The tab bar at the bottom is now a rounded pill only as wide as its tabs, centred, slightly see-through with a soft shadow and no outline. The selected tab is a round white pill (black in light mode) with its name; the others show just their icon.
- **A smaller tab title.** Each tab's title is now 24-point semibold instead of the big bold heading, and sits right under "SeerrCtrl", so lists start higher on the screen.
- **Icons in small tiles.** Icons in lists and settings sit in small rounded grey tiles, and grey icons are drawn in the text colour so they're easier to see.

## v1.14.1 (2026-12-02)

Built and checked by CI only: not yet run on a phone when it was published.

### New

- **Colour from wallpaper.** A new switch in Settings, "Colour from wallpaper", lets SeerrCtrl use your wallpaper's colour (Material You) as its accent instead of its own sky blue, for the glow, switches, highlights and anything else in the accent colour. It's off by default; black, white and the rest of the look stay the same. (1.14.0 already had the colour support but was missing the switch.)

## v1.14.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **No more boxes.** Lists, settings groups, cards and stat tiles no longer sit in grey boxes: everything is straight on the background, separated by spacing and thin lines, like AdCtrl.
- **The big card at the top is no longer a coloured box.** Its big number and text now sit straight on the background in white (black in light mode), with the accent kept for highlights.
- **A simpler header.** The top of each tab shows "SeerrCtrl" small and grey instead of the capitalised wordmark.

## v1.13.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **A new look: Pulse.** SeerrCtrl gets the calmer, more modern design that AdCtrl got first, replacing the violet "Signal" look. Dark mode is now pure black with deeper, borderless cards; light mode is a soft cool white. Dark or light still follows your phone.
- **A colour of its own.** SeerrCtrl's accent is now sky blue instead of violet, so each Ctrl app is easy to tell apart while they all share the same look.
- **The selected tab is a white pill** (black in light mode) in the tab bar, instead of a violet one.
- **Rounder controls.** Switches, chips, small buttons and the profile picture are now fully round.
- **A new font.** Text uses Instrument Sans instead of Space Grotesk, and small labels use it too instead of a monospaced font, so the app reads more calmly. Section names are no longer in capitals.
- **Cards no longer have outlines**; they stand out from the background by their colour alone.

## v1.12.2 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **No more repeated "new request" and "new issue" notifications on busy servers.** SeerrCtrl remembers which pending requests and open issues it already told you about, keeping at most 400. Which 400 it kept was effectively random, so once a server had had more than 400 in total, requests and issues that were still pending or open were forgotten and notified again as new (with Approve and Decline buttons), possibly every 15 minutes. It now always keeps everything that is still pending or open, and the newest of the rest. The lists of your own requests and issues it watches for changes are now also kept to the newest 400 instead of growing forever.
- **Approving or declining several requests finishes even if you leave the tab.** Leaving the Requests tab in the middle of a bulk approve or decline used to make every remaining request fail at once, so only part of the batch was done. The whole batch is now always sent; the result message shows if you're still on the screen.
- **Labels follow a language change straight away.** The request filters (All, Pending, Approved…), the notification types in user and admin settings, the discover sort options, the notification agents and discover slider names in admin settings, some admin form labels, the issue types and the media server names stayed in the previous language after changing the phone's or SeerrCtrl's language until the app was closed. They now switch right away.

### Changed

- **Smaller app.** The release build no longer keeps file names and line numbers for crash reports (nothing in the app reads them) and no longer keeps the whole notifications part of the app unshrunk; only what Android needs to start the background check is kept. Push, notification buttons and the periodic check should work exactly as before; this needs a check on a phone.

### Security

- **"Forgot PIN?" now asks for the phone's own screen lock first.** Resetting the app lock logs you out, so it shouldn't be open to anyone who picks up your unlocked phone. After you confirm, SeerrCtrl asks for the phone's PIN, pattern, password or a fingerprint; only then is the lock reset. Cancelling leaves everything as it was. A phone without a screen lock keeps the old confirmation alone.

## v1.12.1 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Running times use your language's short units.** A film's or episode's running time on its page was always written with English letters (like "1h 45m"). It now uses the phone's own short units, so it reads naturally in Dutch, French and German; English stays as it was.
- **Download status in your language.** Under an active download on a title's page, the status Radarr or Sonarr reports (downloading, paused, queued, completed, delayed, warning, failed) showed as the server's English word. It now uses the phone's language; any other status still shows as the server names it.

## v1.12.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **SeerrCtrl in French and German, following the phone's language.** The whole app is now also translated into French (polite "vous" form) and German (informal "du" form), so it covers English, Dutch, French and German. Android picks the language from your phone's settings and falls back to English for any other language. SeerrCtrl now also tells Android which languages it has, so Android 13 and later offer English, Dutch, French and German under Settings › Apps › SeerrCtrl › Language. Names of products and services (Seerr, Jellyfin, Plex, Radarr, Sonarr, TMDB, ntfy, Discord, Telegram…), technical fields such as SMTP, TTL and cron, and the menu path inside Seerr's own web page stay as they are, and so do texts that come from your server.

## v1.11.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Discord user IDs in a user's notification settings.** Account settings › **Notifications** (your own, or any user's for admins) now has a **Discord user IDs** field when your server's Discord agent can mention people. Current Seerr keeps a list of Discord IDs per user there, and SeerrCtrl had no way to fill it in. Type one ID, or several separated by commas; each must be 17 to 20 digits (the same check as Seerr's web page) and **Save changes** stays off until they are. The **Discord** tab under **Notify me about** now only lists the events your server's Discord agent sends, as the web page does; if it sends none, the tab says so. Built by CI only; not yet run on a phone.

## v1.10.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Share a TMDB or IMDb link to SeerrCtrl.** SeerrCtrl is now in Android's share sheet for text, as **Find in SeerrCtrl**. Share a themoviedb.org page (movie, series, person or collection) or an imdb.com page (title or person) from your browser, the IMDb app or a chat, and SeerrCtrl opens that page, where you request it as usual. TMDB links open directly; an IMDb link is looked up through your own Seerr server first (Seerr's search understands `imdb:tt…`). Only the link is read from what was shared, nothing is requested without your tap, and with the app lock on the page opens after you unlock. If the shared text has no such link, or Seerr finds nothing for it, a line at the bottom says so.
- **Approve or decline several requests at once.** Managers get a **Select several** chip on the Requests tab when there are pending requests. Pending cards then get a checkbox (swiping is off while you pick), with **Select all**, **Approve** and **Decline** above the list. You confirm once, SeerrCtrl sends the decisions to Seerr one after the other (Seerr has no call for several at once), and tells you how many worked and how many failed. Select all covers the requests loaded in the list so far.
- **SeerrCtrl in Dutch.** The whole app is translated into Dutch (Belgian Dutch, informal). Android picks the language from your phone's settings: Dutch on a phone set to Dutch, English otherwise. There is no language switch in the app; Android 13 and later also let you choose a language per app in the phone's settings. Names of services (Seerr, Radarr, Sonarr, Plex, Jellyfin, TMDB, ntfy) stay as they are. Still in English: titles, overviews and error texts that come from your server or TMDB (those follow your Seerr display language), and the names of the raw server settings in the admin pages that SeerrCtrl builds from the server's own setting names. If you change the phone's language while SeerrCtrl is open, a few labels (filter chips, status names, permission names) only switch after the app is closed and opened again.
- **Back up and restore settings** (profile picture › Settings, at the bottom). **Save settings to a file** writes a small file with SeerrCtrl's own settings: poster size, Hide available titles, Open links in the app, which notifications you want, how often the background check runs, and Hide in screenshots and Hide in recent apps. Your server's address, your sign-in, the app PIN, a trusted certificate and the ntfy push address are never written to it. **Restore settings from a file** first shows what the file would set and asks. Restoring never touches the app lock, never turns notifications or instant notifications on or off (that changes how your sign-in is encrypted), never turns a hide switch off and never turns on profile pictures from Gravatar and Plex.
- **Discover opens instantly.** The Discover page is kept on your phone after every load. The next time you open the app the saved rows show at once and are replaced by the fresh page as soon as your server answers; if the server can't be reached, the saved page stays with a line saying so and a **Try again** button. Only the public rows are saved (trending, popular, upcoming, genres, studios, networks and your server's custom sliders, as titles and poster addresses). Recent requests, your watchlist, recently added and the availability badges are never saved: they appear when the fresh page arrives. The saved page is deleted when you sign out or your session ends.

## v1.9.12 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published. It is the first release built with the new build tools (Android Gradle Plugin 9, stricter code shrinking), so update over your installed version and check that your data and settings are still there.

### Fixed

- **Fixed before release: the app would have crashed at start with the new build tools.** SeerrCtrl uses WorkManager for its background work, and WorkManager stores its jobs in a small Room database that is created by name when the app starts. The shrinker (R8) in Android Gradle Plugin 9 is stricter than the old one and removed the constructor that needs, which makes the app stop right at launch (a known problem with Room 2.6.1 under Android Gradle Plugin 9). A keep rule for that constructor, the same one newer Room versions ship themselves, is now in `app/proguard-rules.pro`. No released version was affected: the new build tools have not been in any release. Built by CI only; not yet run on a phone.

### Changed

- **The saved sign-in is unlocked in the background while the app starts.** Opening SeerrCtrl used to stop at the very start to ask the phone's Keystore (on some phones a separate, slow secure chip) for your saved session, before anything else could be set up. That request now starts on a background thread the moment the app starts and runs alongside the rest of the start-up, and the app no longer reads the session for its own use until the first request to your server needs it. The first screen still waits for the answer before it decides whether you're signed in, so it can never briefly show the sign-in screen (or skip the app lock) for an account that is signed in; it just usually finds the answer already there. With the app lock sealing your session nothing changes: it stays unreadable until you unlock.
- **Newer build tools and libraries; nothing changes in how SeerrCtrl looks or works.** SeerrCtrl is now built with the current stable toolchain: Android Gradle Plugin 8.9.1 → 9.5.1, Gradle 8.14.3 → 9.9.2, Kotlin 2.1.20 → 2.4.21 (with its Compose compiler plugin) and Compose BOM 2025.04.00 → 2026.09.00 (Compose 1.12.1, Material 3 1.4.0). The libraries move to the versions the newest Ctrl apps use: activity-compose 1.10.1 → 1.13.0, core-ktx 1.16.0 → 1.18.0, lifecycle 2.8.7 → 2.10.0, navigation-compose 2.8.9 → 2.9.8 and kotlinx-coroutines 1.10.2 → 1.11.0; the Material icon set is now pinned to 1.7.8, the version it already resolved to. Everything else (OkHttp, Coil, WorkManager, biometric, fragment, browser, window) stays on the version it had. No library was added, and the app is still Google-free (CI checks it).
- **Compiled against the Android 17 SDK.** Compose 1.12 needs `compileSdk` 37, so that goes from 36 to 37. The Android versions SeerrCtrl runs on and targets are unchanged (`minSdk` 35, `targetSdk` 36), so Android treats the app exactly as before.
- **The app is shrunk by a newer R8.** Android Gradle Plugin 9 compiles Kotlin itself (the separate Kotlin Android plugin is gone from the build files) and brings the R8 version that understands Kotlin 2.4. SeerrCtrl's own keep rules are unchanged.
- The checksums Gradle verifies every download against (`gradle/verification-metadata.xml`) were regenerated on CI for the new versions. Built and checked by CI only; not yet run on a phone.

### Security

- **The signing key is no longer available to the build.** Until now the release key and its passwords were present in the same GitHub Actions job that runs Gradle, so any build plugin or library could in principle have read them. The build job now has no secrets at all and produces an unsigned APK. A separate job, which checks out no code and runs no Gradle, signs it with `apksigner`, and then refuses to hand it on unless it is signed by exactly the certificate published in SECURITY.md and README.md and its contents are identical to what the build job made. Releases are signed with the same key and the same signature scheme (v2) as before, so updates install as usual. The app itself is unchanged by this.
- **The build checks that the published fingerprint and the enforced one are the same.** If `build.yml`, SECURITY.md and README.md ever disagree about the signing certificate, the build fails.

### Project

- **Builds no longer use a saved Gradle cache.** Builds of Ctrl apps sometimes failed with "Dependency verification failed ... from repository Gradle Central Plugin Repository", and kept failing until the caches were deleted by hand. The cause (reproduced on DateCtrl): with a restored cache Gradle still fetches the plugin files from Maven Central on every build; when Maven Central can't be reached for a moment, Gradle takes the Kotlin plugin "marker" file from the Gradle plugin portal instead, the portal serves a different file under the same name, verification rightly refuses it, and the failed run then saved that state as the cache for every later run. Now every build and the weekly code scan start from a clean Gradle home, and the plugin portal is no longer a plugin source at all (`settings.gradle.kts`): everything the build needs is on Maven Central and Google's Maven. Dependency verification itself is unchanged and as strict as before. Builds take a minute or two longer.

## v1.9.11 (2026-11-20)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Quicker start and less work in the background.** Your saved sign-in is unlocked with the phone's Keystore (on some phones a separate secure chip, which is slow). SeerrCtrl asked for that several times while starting, again every time the main screen redrew, and again for every background notification check. It now asks once and remembers the answer for as long as the saved sign-in stays the same; it is forgotten when the sign-in is saved again, when you log out and when the app's data is cleared. With the app lock sealing your sign-in, what is remembered is still the sealed form, so nothing more is readable while the app is locked than before.
- **Rows of posters redraw with less work.** Removing doubled titles from a row (TMDB sometimes lists one twice) is done once per list instead of on every redraw of the row. The rows look the same.
- **Artwork and the Plex sign-in share their connections.** The two connection handlers for outside services (TMDB, Plex, Gravatar) had identical rules but each kept its own connections and threads; one is now built from the other. The rules are unchanged: https only, normal certificate checks and never your Seerr session cookie.

SeerrCtrl has no home screen widgets or quick settings tiles, so there was nothing to remove there.

## v1.9.10 (2026-11-13)

### Security

- **Saved logins are protected by the phone's secure chip where it has one.** On a fresh install (or after clearing SeerrCtrl's data), the key that encrypts your Seerr session is now created in the phone's StrongBox secure element when the phone has one, and in the normal Android Keystore otherwise. If you already use SeerrCtrl nothing changes for you: your existing key keeps working and you stay signed in.

### Project

- The Gradle wrapper download is now checked against its published SHA-256 checksum before a build runs.

## 1.9.9

### Changed

- **Slightly smaller download.** The bundled JetBrains Mono font (numbers, readouts and labels) no longer carries the Cyrillic, Vietnamese and maths-alphabet letters SeerrCtrl never shows itself, which takes about 0.1 MB off the download and 0.2 MB off the installed app. Everything looks the same; if a name or a log line shown in that font uses one of those scripts, those letters are now drawn with your phone's own font.
- **One font file for Space Grotesk instead of four.** Regular, Medium, SemiBold and Bold now all come from one variable font file, which takes about another 0.15 MB off the download. Text should look the same as before.

## 1.9.8

### Changed

- **Needs Android 15 or newer.** Android 13 no longer gets security updates and Android 14's updates end in early 2027, so SeerrCtrl now supports Android 15, 16 and 17 only. On older phones the version you have keeps working, but it won't get updates.

## 1.9.7

### Security

- **No overlays over sensitive screens.** While sign-in, the lock screen, a PIN screen, "Forgot PIN?", a screen that shows API keys, passwords or tokens (server settings, a user's settings, push setup), or a confirmation to delete something, log out, trust a server certificate or use plain HTTP is showing, other apps' floating windows (chat heads, screen overlays) are hidden over it, so no other app can cover it or put a fake screen on top. They come back as soon as that screen closes, and work as usual everywhere else. This uses a new install-time permission, "Hide other apps' floating windows"; there's no prompt.
- **PIN screens hidden from accessibility misuse.** On Android 14 and newer, the lock and PIN screens are marked as sensitive, so apps that misuse accessibility access can't read them. Real accessibility tools such as TalkBack keep working. Sign-in and other password fields aren't marked, so password managers keep filling them as before.
- **Stricter intents from other apps.** On Android 16 and newer, other apps can only reach SeerrCtrl with an intent that really matches it. Opening the app, "Open in SeerrCtrl" links from ArrCtrl and push through ntfy work as before.

### Changed

- **Built for Android 16** (target API level 36). Nothing changes in how the app looks or works: Back already uses Android's predictive back gesture, and the app was already edge to edge.

### Project

- **Checked dependencies:** every library and build plugin download is now checked against sha256 checksums in `gradle/verification-metadata.xml`, and the build fails on any mismatch.
- **Verifiable releases:** this is the first release with a signed build provenance attestation and the APK's SHA-256 in the release notes. The README explains how to check a download with `gh attestation verify`.

## Project updates (2026-11-05, workflows)

No new app version: these changes are to the repo's build workflows only.

### Project

- **Signed build provenance:** every release from now on gets a GitHub build attestation, signed through Sigstore, which proves the APK was built by this repo's workflow from the tagged commit. You can check it with `gh attestation verify`.
- **Checksum in the release notes:** the release notes end with the APK's SHA-256, so you can check a download before installing it.
- **Least privilege:** the workflows get no permissions by default; each job gets only what it needs, and only the release job can write to the repo.
- **Workflow security check:** a new zizmor check runs on every change to the workflows, offline, with zizmor pinned by its checksum.
- **Code scanning:** CodeQL analyses the app's code every week and on every app change; results go to the repo's Security tab.
- **Dependency checksums:** a new manually started workflow writes `gradle/verification-metadata.xml`, the list of sha256 checksums every library and build plugin download is checked against.

## 1.9.6

Tighter app lock for notifications, and sign-ins can't be forwarded to another server by a redirect.

### Security

- **Passwords and API keys never follow a redirect to another server.** If your Seerr server (or something in front of it) answered with a redirect to a different address, SeerrCtrl could send the same request there again, including your password when signing in or API keys when saving settings. It now refuses such a redirect and shows an error instead. Redirects that stay on your own server work as before.
- **No details in notifications while the app lock is on.** With a PIN set, notifications now only say what kind of news it is ("Request update", "New request", "Issue update") with "Unlock SeerrCtrl to see details", and no title, requester name, comment or poster, so nothing shows in the notification shade either. Tapping one still opens that movie, series or issue, behind the lock.
- **Turning the app lock on also hides notifications already in the shade.** Ones posted before you set the PIN are replaced right away by the same generic text, without their Approve/Decline buttons.
- **Approve/Decline respects the lock-again time.** An older notification button could still approve or decline a request after you'd been away longer than your "Lock again" setting, as long as SeerrCtrl hadn't been reopened yet. The app now counts as locked as soon as that time has passed, so the button asks you to open and unlock SeerrCtrl first.

### Changed

- **README:** the App lock line now says exactly when your sign-in is sealed with your PIN (only while notifications are off; otherwise it's encrypted with the Android Keystore, as the Security section already explained).

## 1.9.5

Fewer permissions and stricter backup rules. Nothing changes in how you use the app.

### Security

- **Two permissions removed.** SeerrCtrl no longer asks for **use fingerprint hardware**, the old fingerprint permission that only Android 8 and older use (fingerprint unlock for the app lock uses **use biometric hardware**, as before), or for **run foreground service**, which the background check never needed: it's a short background job and never shows an ongoing notification. Both were added by libraries, not by SeerrCtrl.
- **One less entry point from other apps.** A receiver that a library adds for app-store and developer tools, which other apps could send to, is removed. SeerrCtrl's launcher screen, its `seerrctrl://` links for ArrCtrl, and the ntfy push receiver (which ignores anything without SeerrCtrl's secret token) are the only parts other apps can reach.
- **Backups exclude everything, including device-protected storage.** SeerrCtrl was already left out of Android's cloud backup and phone-to-phone transfer; the rules now also name the storage that's readable before you first unlock the phone, so nothing of SeerrCtrl's can end up in a backup on any phone.
- **No debug, info or verbose logging in release builds.** SeerrCtrl's own code doesn't log, and the release build now also drops this logging from the libraries it uses.

### Project

- **README:** the permissions table lists every permission the app has, with what it's for (including the ones Android's job scheduler adds for the background check); the Privacy section lists every site SeerrCtrl can contact or open and says your session only ever goes to your own server; the Ctrl series list has all 28 apps.
- **Build:** every build checks the Gradle wrapper hasn't been tampered with, and fails if Google Play services, Firebase or ML Kit ever end up in the app.
- **Repo:** `.gitignore` also keeps signing files (`*.p12`, `*.jks.b64`, `keystore.properties`) and `google-services.json` out of the repo.

## Project updates (2026-11-03)

### Project

- **README:** the Ctrl series list now links to ChatCtrl, the Matrix chat app in the series. No app changes, so no new version.
- **README:** the Ctrl series list now includes SumCtrl, the offline calculator, unit converter and work-tools app. No app changes, so no new version.

## 1.9.4

The app lock now also covers the Approve and Decline buttons on notifications, plus a safer push setup screen.

### Security

- **Approve and Decline on notifications respect the app lock.** Until now, a request could be approved or declined from a notification after unlocking the phone, without SeerrCtrl's own PIN. With the app lock on, new-request notifications no longer have these buttons: tap the notification to open SeerrCtrl, unlock it and decide there. Buttons on notifications posted before you turned the lock on only work while SeerrCtrl is unlocked; otherwise the notification asks you to open and unlock the app. Without the app lock nothing changes: the buttons are there and need the phone unlocked, as before.
- **The push setup screen is kept out of screenshots.** It shows your ntfy push address, which can wake SeerrCtrl, so it's now always hidden from screenshots and screen recordings, like sign-in and the server settings.

### Project

- New **SECURITY.md** explaining how to report a security problem privately, and how releases are built and signed.
- Bug reports and feature requests now use short forms on GitHub, with a reminder to leave out server addresses, passwords and API keys.
- README: clearer install steps for people new to GitHub, a new **Is it safe to install?** section with the signing fingerprint and what each permission is for, a **How SeerrCtrl is made** section, the full Ctrl series list, and the empty Screenshots section removed.

## 1.9.3

### Fixed

- **Bottom sheets no longer show a stray grey box or outline.** The thin border added to bottom sheets in 1.7.0 was drawn in the wrong place: a grey rectangle could sit partway down an open sheet, cutting across its rows, with a stray rounded outline near the top of the screen. Sheets are now just the card colour (white in light mode, dark grey in dark mode) with 26 dp rounded top corners and no outline; the darkened background behind them already sets them apart. Their colours, corners, drag handle and behaviour are unchanged. This affects every bottom sheet in the app:
  - **Discover filters** (the filter button on Movies, Series and genre/studio lists).
  - **Manage** on a movie or series page (availability, data and blocklist actions).
  - **Every choice list in Settings** and elsewhere that opens as a sheet (lock again after, check every, poster size and the others).
- Dialogs keep their thin border (it was always drawn in the right place there), and popup menus keep the flat look from 1.9.2.

## 1.9.2

### Fixed

- **Popup menus no longer show a grey box.** Menus that open from a button or a drop-down field had a grey, square-ish edge around them (most visible in light mode), from a shadow drawn inside the menu's popup window. They now use the flat Signal look in both light and dark mode: the card colour (white in light mode, dark grey in dark mode), 16 dp rounded corners, a thin 1 dp border and no shadow. Menu text uses the normal text colour, icons are muted grey, disabled items are greyed out, and **Delete** in an issue comment's menu is shown in red. Nothing changed in what the menus do. Menus touched:
  - **Issues**: the menu on a comment (**Edit**, **Delete**).
  - **Users**: the **Sort** menu, and the add-users menu (**Create local user**, **Import users** from Jellyfin/Emby, **Import Plex users**).
  - **Every drop-down field**, which all share one picker: **Sort by** and the other pickers in the Discover filters; server, quality profile, root folder, language profile and requesting-user pickers in the **Request** dialog; the season and episode pickers in **Report an issue**; the choice fields in **Server settings**; and the slider type when adding a Discover slider.

## 1.9.1

Fixes for crashes around closing the app and from other apps, and a few privacy tightenings.

### Fixed

- **No crash when the app closes while it locks.** With the app lock set to lock as soon as you leave, closing SeerrCtrl (Back on the first screen, or swiping it away in recent apps) could try to open the lock screen on a window that was already going away, and Android stopped the app. The lock screen is now only shown while the app is still open; it still locks, and the next start always opens on the lock screen.
- **No crash when the fingerprint prompt can't open in Settings.** Turning on **Unlock with fingerprint** while the app was leaving the screen could make Android refuse the prompt and close the app. You now see "couldn't set up fingerprint unlock" and can try again.
- **No crash from a broken push or link.** A push from ntfy or a link from another app with unreadable contents is now ignored instead of stopping SeerrCtrl. The background check still picks up whatever a lost push was about.
- **No crash in rows that list the same title twice.** Cast, crew, recommendations and other poster rows could crash a movie or series page when TMDB listed a title or person twice. Each one now shows once.
- **Copying the push address or payload** no longer crashes on phones that briefly refuse clipboard access; it simply doesn't copy.

### Security

- **Stricter check of pushes from ntfy.** The secret token of SeerrCtrl's push registration is compared in constant time, and nothing is accepted before a registration exists.
- **One less component open to other apps.** WorkManager's diagnostics receiver (only used for developer dumps over USB) is removed from the app.

### Changed

- **Privacy section of the README** now lists your ntfy server (only with Instant notifications on) among the servers SeerrCtrl can reach.
- Internal cleanup: removed unused texts left over from the old theme settings.

## 1.9.0

Instant notifications through ntfy, set up from the app, and an "Open in ArrCtrl" button on movie and series pages.

### New

- **Instant notifications with ntfy.** In **Settings › Notifications** (tap your profile picture), **Instant notifications** lets you pick **ntfy** instead of **Off (background checks only)**. SeerrCtrl then registers with the ntfy app (UnifiedPush) and gets its own push address on your ntfy server. Seerr's Webhook agent posts to that address the moment something happens, ntfy wakes SeerrCtrl, and SeerrCtrl asks your Seerr server for the details and shows the same notifications as the background check: your request approved, declined, failed or available, new requests waiting for approval with **Approve** and **Decline** buttons, new issues, replies on issues and issues resolved or reopened. ntfy is the only push app SeerrCtrl uses; nothing goes through Google.
- **Background checks stay on as the fallback.** The checks every 15, 30 or 60 minutes keep running with push on. Pushes and checks share what was already notified, so each event is only shown once, whichever arrives first, and nothing is missed if a push gets lost.
- **Push status line.** Shows whether push is off, waiting for ntfy, on (with when the last push arrived), whether ntfy's server can't be reached for now, or why ntfy refused to register SeerrCtrl. If ntfy isn't installed there's an **Install** button (F-Droid), and if ntfy is battery-restricted a row opens its App info so you can set Battery to Unrestricted.
- **Set up Seerr's webhook.** A new page shows exactly what to enter in Seerr's Webhook agent: the webhook URL (your push address), an empty Authorization header, the JSON payload to paste, and which notification types to tick. The URL and payload copy with one tap and are kept out of clipboard previews, because anyone with the push address can wake the app.
- **Set up automatically.** If your account may change Seerr's settings, **Set up Seerr's webhook for me** turns on Seerr's Webhook agent with your push address, the payload and every request and issue type, after you confirm. If the agent already posted somewhere else, the confirmation names that address, since Seerr's webhook can only post to one.
- **Send a test push.** Posts to your push address like Seerr will; when it comes back through ntfy, a "Push works" notification shows. A test sent from Seerr's own Webhook page shows the same notification.
- **Open in ArrCtrl.** Movie and series pages get a button that opens the title in ArrCtrl (Radarr or Sonarr), with the TMDB id for movies and the TVDB and TMDB ids for series. It only shows when ArrCtrl is installed; an older ArrCtrl without the link just opens.

### Privacy and security

- **Pushes carry no titles or names.** The payload only says what kind of event happened and the request or issue number, so no titles, usernames or comments pass through your ntfy server. SeerrCtrl looks those up on your Seerr server itself, so a forged push can at most make the app check your server early.
- **Only ntfy can talk to SeerrCtrl's push receiver.** Every message must carry the secret token of SeerrCtrl's registration, and on Android 14 and newer a sender that identifies as any other app is ignored.
- **Signing out drops the push address.** The registration with ntfy is removed, so a webhook left on that server can never wake the app again. Pick ntfy again after signing in for a new address.

### Fixed

- **Build fix before release:** the first 1.9.0 build failed because some new push texts had apostrophes Android's resource compiler doesn't accept unescaped. They are now escaped (commit 70acade); the released 1.9.0 APK already contains this fix, so nothing changes for you.

## 1.8.0

Light mode that follows the device theme: SeerrCtrl is now light when your phone is in light mode and dark when it's in dark mode, switching straight away when you change it.

### New

- **Light mode that follows the device theme.** SeerrCtrl follows Android's dark theme setting, including scheduled switching (sunset to sunrise, bedtime). There's still no theme setting in the app, and still no wallpaper colours: it simply matches your phone. Switching while the app is open changes it right away, without restarting the app or losing what's on screen.
- **Signal Light palette.** In light mode the background is a warm off-white (#F5F5F1), cards, sheets and dialogs are white with a thin light grey border, text is near-black, and secondary text is a mid grey. The dark mode from 1.7.0 is unchanged.
- **Same violet accent, readable on white.** Filled accent areas keep the light violet (#B48CFF) with dark content in both modes: the Discover hero card, the Request, Play and other main buttons, the selected tab, switches that are on, selected filter chips, the profile picture on the You page and the PIN cells. Accent text and icons on a light background (the slash in SEERR/CTRL, "See all", ■ AVAILABLE and ■ OPEN status words, the watchlist icon when a title is on your list, the outline of a text field you're typing in, the fingerprint key on the lock screen) use a deeper violet (#6A3BDB) in light mode so they stay easy to read.

### Changed

- **Status and navigation bars** match the background in both modes, with light icons in dark mode and dark icons in light mode. Before the app has drawn, the window is already the right colour, so there's no dark flash in light mode or light flash in dark mode.
- **Every screen and part works in both modes:** the tabs and the floating tab bar (white at about 92 % with a light border in light mode), movie and series pages, request and issue lists, swipe to approve or decline, settings and the You page, dialogs and bottom sheets, text fields, switches (light grey track with a grey knob when off), progress bars (light track with a near-black fill), the calendar, the lock screen and the PIN pad (white keys with a light border, light grey empty PIN cells). Errors use a deeper red (#D93636) on light backgrounds.
- **Studio and network logos** on Discover stay on dark tiles in light mode too, because the logos themselves are white.

## 1.7.0

SeerrCtrl gets the new Ctrl / Signal look shared by the whole Ctrl series: near-black, one violet accent, Space Grotesk and JetBrains Mono. Everything works as before; only the look changed.

### Changed

- **New dark look, everywhere.** The app now uses one fixed dark palette: a near-black background (#08080A), dark grey cards and sheets (#141417) with a thin border, light text (#F4F4F2), muted grey for secondary text, and one violet accent (#B48CFF) for what matters most (the selected tab, the main button, switches that are on, available titles). The status and navigation bars match the background, edge to edge, with light icons.
- **New fonts, built into the app.** All text is set in Space Grotesk; numbers, dates, server addresses, section labels and the SEERR/CTRL name use JetBrains Mono. Both fonts are bundled (SIL Open Font License 1.1, licence texts included in the app), so nothing is fetched from Google or anywhere else.
- **Top of every tab.** Discover, Search, Requests, Issues and More now show the **SEERR/CTRL** wordmark at the top left (the slash in the accent colour) and your profile picture at the top right as a 44 dp rounded square with your initials or Seerr avatar. A small accent square on its corner shows you're signed in. The tab's name sits underneath as a large bold headline. Tapping the picture still opens the You page, which is still the only way into Settings.
- **Discover hero card.** The top of Discover has a big accent card with one number: requests waiting for approval if you manage requests, or the number of requests made from your account otherwise. Tap it to open the Requests tab. Pull to refresh updates it too.
- **Posters and rows.** Posters have 14 dp rounded corners and a thin border. The Movie/Series tag is a small dark mono label and availability is a square accent dot in the corner. Row titles are plain semibold text, "See all" is a small mono accent link, and genre, studio and network tiles use the dark card style.
- **Status in words, not coloured pills.** Request, availability and issue states are now shown as mono capitals with a small square dot ("■ AVAILABLE", "■ PENDING"): accent for available and open, light for approved and processing, grey for pending and resolved, red for declined and failed.
- **Movie and series pages.** The back button is a 44 dp rounded square. **Request** and **Play** are large accent buttons, the 4K request, trailer and other actions are dark outlined buttons, and the watchlist, report and manage actions are square buttons. Ratings, the facts table (with mono labels), seasons (as plain rows with "S01"-style numbers), downloads (thin 6 dp progress bars), issues and keywords all follow the new style.
- **Request and issue lists.** Cards use the new dark card style with 22 dp corners and a thin border. Swiping a pending request shows "APPROVE" or "DECLINE" in mono capitals. Filter chips are rounded rectangles with the accent fill when selected.
- **Floating tab bar.** The bottom bar is a dark rounded bar floating above the navigation bar. The selected tab is an accent block with its icon and name; the other tabs show only their icon. The frosted blur behind the old bar is gone, and lists get enough room at the bottom so nothing hides behind the bar. On tablets and unfolded phones, the side rail uses the same accent selection.
- **Detail screens.** Every screen opened from a tab has a square back button and its title in Space Grotesk, without a coloured app bar.
- **Switches.** All switches are rounded rectangles: an accent track with a dark knob when on, a dark grey track with a grey knob when off. TalkBack still reads them as switches.
- **Lock screen.** The lock screen shows an accent rounded square with a lock, "VKNXWORKS · CTRL", **Locked** in large type, square PIN cells (filled in the accent colour as you type) and a three-column keypad with large rounded keys in JetBrains Mono. Fingerprint unlock is the accent-outlined key at the bottom left of the keypad (it replaces the "Use fingerprint" button under it), and delete is the key at the bottom right. "Forgot PIN?" stays under the keypad. The same keypad is used to set, change or turn off the PIN. How the lock works hasn't changed.
- **You page.** Your picture is a 68 dp accent rounded square with your initials, next to your name and the address of your Seerr server in mono type. Settings, Server and About are grouped in dark cards with mono section labels and thin dividers between rows. **Support SeerrCtrl** is now a large accent button at the bottom, above the version line and "GOOGLE-FREE · TELEMETRY-FREE · ARM64".
- **Settings.** Groups have mono section labels ("PRIVACY AND SECURITY", "NOTIFICATIONS") and dark cards with thin dividers; row icons are plain outlined icons instead of tinted circles. The settings themselves (app lock, Hide in screenshots, Hide in recent apps, notifications and the rest) are unchanged.
- **Dialogs, sheets and text fields.** Dialogs and bottom sheets are dark cards with 26 dp corners and a thin border. Text fields are dark with a thin border and 16 dp corners, and get an accent border and cursor while you type. Messages at the bottom of the screen use a dark rounded box.

### Removed

- **Theme choice and wallpaper colours.** The Signal look is dark only, so **Settings › Appearance › Theme** (Follow system, Light, Dark, Pure black) and **Use wallpaper colours** are gone. Whatever you had picked before, SeerrCtrl now always uses the new dark look. Poster size stays.

## 1.6.5

### Fixed

- **SeerrCtrl asks for notification permission at the right time.** On a new install, Android's "Allow notifications?" question now comes up once SeerrCtrl's own screens are on show: after you've signed in, unlocked the app and finished setting a PIN. Before, it could be asked while the lock screen or a PIN screen was showing, where the question could be hidden or dropped, and then never came back, so request and issue notifications were silently never shown. It's still only asked automatically once, and not at all if you've turned notifications off in SeerrCtrl.
- **Settings shows when notifications are blocked.** If Android isn't letting SeerrCtrl show notifications (you tapped "Don't allow", or turned them off in Android's settings), **Settings → Notifications** now shows a **Notifications are blocked** row with an **Allow** button, and the Notifications switch shows as off instead of looking on. Tapping **Allow** (or the switch) asks Android again, or, once Android won't ask any more, opens SeerrCtrl's notification settings so you can turn them on there. Coming back to the app updates the row straight away, without leaving and reopening Settings.
- **Notifications switched off in Android's settings are recognised.** SeerrCtrl used to count notifications as allowed when the permission was granted even if you had turned all of its notifications off in Android's settings. Both are now checked.

## 1.6.4

### Fixed

- **Fingerprint unlock works again after you leave the app.** Once you'd left SeerrCtrl with the back gesture or by swiping home, the lock screen no longer asked for your fingerprint when you came back, and tapping **Use fingerprint** could do nothing either; only the PIN worked until the app was force-closed. The fingerprint prompt was asked for while SeerrCtrl was still going to the background or coming back on screen, the phone dropped it without answering, and the lock screen never asked again for that lock. Now the prompt only opens once SeerrCtrl is fully back on screen, a prompt that never answered can't block the next one (tapping **Use fingerprint** always opens a fresh one), and the lock screen offers your fingerprint again every time you come back to it. The same applies to the prompt for turning on fingerprint unlock in **Settings**.

## 1.6.3

### Privacy

- **No hidden dependency list in the APK**: Android's build tools used to tuck an encrypted list of the app's libraries, readable only by Google, into the APK's signature block. It's no longer added, so the APK holds nothing that only Google can read and passes F-Droid's check for it. Nothing changes in the app itself.

## 1.6.2

### Changed

- **Tab titles match the other Ctrl apps**: the big titles on Discover, Search, Requests, Issues and More are now the same size and weight as in ProxCtrl, NaviCtrl and the rest of the series (slightly larger, regular weight instead of bold), with the same spacing around them and your profile picture in the same place.
- **Whole sentences instead of joined pieces, ready for translations**: calendar entries ("S2E5 · episode name", "In cinemas · note"), issue notifications ("Alex: reported a problem"), who requested something and when, discover slider details, the server line on the You page and the " · " between details are now each one piece of text. The wording stays the same.

## 1.6.1

### Changed

- **All text is now in one place, ready for translations.** Over 700 pieces of text that were written straight into the code (Discover, Search, Requests, Issues, media and people pages, the request and report dialogs, server settings, users, the calendar, sign-in, certificate warnings, notifications and their channels, and error messages) now come from the app's text resources. The wording stays the same.

### Fixed

- **Counts read correctly in the singular and plural**: "1 season", "1 episode", "1 user", "1 movie", "1 request", "1 comment", "Request 1 season" and "Permissions for 1 user" instead of "1 seasons", "1 users" and so on, in the app and in notifications.

## 1.6.0

Settings now open from your profile picture, the same way as in every other Ctrl app.

### Changed

- **Settings moved to your profile picture**: your profile picture now sits at the top right of every tab (Discover, Search, Requests, Issues and More). Tap it to open the new **You** page. Before, settings were under **More › App settings**, and that row is gone, so the profile picture is now the only way in.
- **The You page** shows your picture, name, account type and email at the top, then **Profile** (your requests, quota and stats) and **Account settings** (name, region, notifications and password on your Seerr server), the **Server** you're signed in to (address, Seerr version, and **Trusted certificate** when you use a self-signed certificate), then **Settings** and **Log out**, and the **About** section with the version at the bottom. Profile, Account settings, the server details, Log out and About used to be on the More tab or at the bottom of App settings.
- **Your profile picture** is your Seerr avatar. Pictures from Gravatar and Plex still only load when **Profile pictures from Gravatar and Plex** is on; otherwise your initial shows, on the same tinted circle as in the other Ctrl apps.
- **App settings is now called Settings** and holds only the settings themselves, in the series order: **Appearance**, **Notifications**, **Privacy and security** and **Browsing**. Nothing in them changed.
- **The More tab** keeps its real features: **Watchlist** and **Upcoming**, and for managers **Users**, **Blocklist** and **Server settings**. Your name and picture at its top moved to the You page.
- **The Search tab** now has a "Search" title like the other tabs, with the profile picture next to it, above the search box.
- **README**: Getting started says what's behind the profile picture, and every path to a setting now starts with "tap your profile picture".

## 1.5.4

### Changed

- **Hide in screenshots** and **Hide in recent apps** are now two separate switches in More › App settings › Privacy and security, both off by default, the same in every Ctrl app. Hide in screenshots makes screenshots and screen recordings show a blank screen; Hide in recent apps shows a blank card in the recent-apps view instead of the app (screenshots still work). Before, one setting, "Hide in screenshots and recent apps", blocked screenshots and was on unless you turned it off, and the recent-apps view always showed a blank card. **What changes for you:** if you had turned that setting on yourself, both new switches are on. If you never changed it, both are now off, so screenshots work and the recent-apps view shows SeerrCtrl; turn them on if you want the old behaviour. With the app lock on, the recent-apps view always shows a blank card.
- **Always protected, whatever the switches say:** sign-in, the lock screen, the PIN screens and the server settings (with their API keys and passwords) are never in screenshots, screen recordings or casting.
- The app lock's text and the Privacy and security rows now come from the app's translatable text resources, with the same wording as the other Ctrl apps. Nothing else changes in how they work.
- **README**: the App lock section now uses the same wording as the other Ctrl apps and describes the two switches.

## 1.5.3

### Security

- **Sign-in, the lock screen and the PIN screens are never in screenshots, screen recordings or casting**, whatever "Hide in screenshots and recent apps" is set to. This covers the sign-in screen where you type your password or Plex and Quick Connect details, the lock screen, and choosing, changing or confirming your app PIN. A recording would otherwise show which keys of the PIN pad were pressed.

## 1.5.2

The app lock and App settings now look and work the same as in every other Ctrl app.

### Changed

- **New lock screen look**, the same as in the other Ctrl apps: a round lock badge, PIN dots that show a spinner while your PIN is checked, and **Forgot PIN?** (it still asks first, then logs out and resets the lock).
- **Turning the app lock on, changing the PIN and turning the lock off now use the same full-screen PIN pad** as the lock screen, instead of a dialog with text boxes. Choosing a PIN asks for it twice; changing it asks for your current PIN first; turning the lock off asks for your PIN.
- **App settings are grouped like in the other Ctrl apps**: **Appearance**, **Notifications**, **Privacy and security**, **Browsing**, **Server** and **About** at the bottom. Rows have the same look as the other apps, and choices such as Theme, Poster size, Lock again and Check every open a list to pick from. The same look applies to the More tab and the server settings.
- **Privacy and security** (formerly "Security") has the same rows, wording and icons as every Ctrl app: **App lock**, **Change app PIN**, **Unlock with fingerprint**, **Lock again** and **Hide in screenshots and recent apps** (formerly "Hide content in screenshots & recents"). **Profile pictures from Gravatar and Plex** moved here from Browsing, and a note under the section says what SeerrCtrl connects to.
- **Theme choices are the same as in the other Ctrl apps**: Follow system, Dark, Light or **Pure black**. Pure black is now one of the themes instead of a separate switch: if you had Dark with pure black on, you now get the Pure black theme; with "System" and pure black on, SeerrCtrl follows the system with the normal dark colours (pick Pure black again if you want it). "Material You colours" is now called **Use wallpaper colours**.
- **The fingerprint prompts** now say what they're for ("Confirm it's you to see your requests" when unlocking, "Confirm your fingerprint" when turning fingerprint unlock on).
- **README**: a new App lock section that explains the PIN, fingerprint unlock, the wrong-PIN wait, Lock again, hiding the app in screenshots and recent apps, how notifications work while locked, and Forgot PIN. The Ctrl series table now lists AdCtrl and MemoCtrl.

### Security

- **Open dialogs and menus are covered by the lock.** When SeerrCtrl locked while a dialog, menu or sheet was open (a request, an issue report), that window could stay on top of the lock screen. The lock screen is now a full-screen window of its own above everything else in the app.

## 1.5.1

### Security

- **Trips out of the app no longer skip the lock if you stay away.** Links, trailers, the calendar and Android's settings and permission prompts still don't count as leaving the app, but if you don't come back within 5 minutes (or your "Lock again" time, if that's longer), SeerrCtrl locks anyway. Before, such a trip never locked, however long you were gone.

## 1.5.0

The app lock now works the same way in every Ctrl app, with the strongest protection of the options we compared.

### Changed

- **PINs now need at least 6 digits** (up to 12), and very obvious ones such as 111111 or 123456 are refused. If your PIN has 4 or 5 digits, it still unlocks SeerrCtrl once after updating, and then you choose a new one before going on.
- **Fingerprint unlock has to be turned on again** after updating (**More > App settings > Unlock with fingerprint**), because it now unlocks a different, stronger key. The PIN is also needed instead of the fingerprint after the phone restarts and at least every 72 hours, the same as Android does for your screen lock.
- **"Lock again" has more choices**: as soon as you leave the app, after 1, 5 or 15 minutes away, after 1 hour away, or only when the app restarts. "Instantly" stays as "As soon as you leave the app"; "30 s" becomes "As soon as you leave the app", so nothing waits longer than before. New setups start with "As soon as you leave the app".
- **Opening a link, a trailer, a calendar app or Android's settings from SeerrCtrl no longer counts as leaving the app.** Coming straight back doesn't ask for the PIN again; going to the home screen or another app yourself still does.
- **What you were doing is still there after unlocking**: a half-written request or issue report stays open underneath the lock instead of being closed.
- **"Forgot PIN? Log out"** now asks first, explains that the PIN can't be recovered, and turns the app lock off along with logging out.

### Security

- **Your sign-in is encrypted with your PIN while SeerrCtrl is locked.** The key that decrypts it only exists in memory while the app is unlocked and is wiped the moment it locks, so a locked app, or a copy of its files, can't use your Seerr session. **Exception:** while notifications are on, background checks need the session when the app isn't open, so it stays encrypted only with the phone's Keystore, as before. Turn notifications off for the full protection; the App lock setting says which applies.
- **The PIN can't be guessed off the phone.** It's never stored. It's stretched with 600,000 rounds of PBKDF2 (was 120,000) and mixed with a secret held in the phone's secure hardware (StrongBox where available), so copying SeerrCtrl's files to a computer isn't enough to try PINs there.
- **Fingerprint unlock can't be faked**: the fingerprint unlocks the key that opens your sign-in, inside the phone's secure hardware, so a tampered "success" on a rooted phone opens nothing. Adding a new fingerprint turns fingerprint unlock off until you turn it on again.
- **Wrong PINs still lock the screen** (30 seconds after 5 tries, doubling up to 15 minutes). Restarting the app or the phone, or changing the clock, doesn't reset the wait, and a wait running when you update carries over.

### Changed (README)

- **README**: the App lock line describes the new PIN, fingerprint and encrypted sign-in

## 1.4.12

### Changed

- **64-bit ARM phones only.** SeerrCtrl now ships only the 64-bit ARM (arm64-v8a) build that nearly every phone from the last several years uses, like every Ctrl app, so the download is smaller. Old 32-bit phones and x86 devices (emulators, some Chromebooks) are no longer supported.
- **README**: Requirements say 64-bit ARM phones only

## 1.4.11

### Privacy

- **Google-free and de-Googled.** SeerrCtrl has no Google Play services, Firebase or other Google services and never contacts Google. This release removes the last mention of Google from inside the app (a note in the app's setup about emoji fonts), so nothing Google-related is left in it. Nothing changes in how the app works: emoji still use your phone's own emoji font, and SeerrCtrl works the same on de-Googled phones (GrapheneOS, CalyxOS, /e/OS, LineageOS without Google apps)

### Changed

- **README**: the "Google-free" line now reads "Google-free and de-Googled" and names the de-Googled phones SeerrCtrl works on

## 1.4.10

### Privacy

- **No more usage stats: SeerrCtrl is now telemetry-free.** The optional anonymous usage stats are gone completely, along with the Usage stats setting in More > App settings and the one-time question after signing in. The app no longer contacts VKNXWorks' stats server at all, and the settings it used are deleted from your phone when you update. SeerrCtrl now only talks to your Seerr server, plus TMDB's image server, plex.tv and Gravatar in the same cases as before (see Privacy in the README)

### Changed

- **README**: a Screenshots section (screenshots are coming soon), a new Privacy section and a "Telemetry-free" badge, and a link preview image (`.github/assets/social-preview.png`) with SeerrCtrl's icon, name and summary, for when the repo is shared on Reddit, Discord or elsewhere

## 1.4.9

### Changed

- **One About section in every Ctrl app**: Support, Report a bug, Source code and Licence (GPL-3.0), with the version underneath, at the bottom of More > App settings
- New **Report a bug** row opens SeerrCtrl's GitHub issues, where you can report a problem or suggest an idea
- New **Source code** row opens SeerrCtrl's GitHub repository, and **Licence** opens the GNU General Public License v3.0 that SeerrCtrl is released under
- The version row in About is replaced by a small "SeerrCtrl <version> · VKNXWorks" line under the section, and every About row now shows an arrow to show it opens a page

## 1.4.8

### New

- **Support SeerrCtrl** is now the first row under **About** in **More > App settings**. Tapping it opens VKNXWorks' GitHub Sponsors page (in the in-app browser tab if you've turned on **Open links in the app**, otherwise in your browser). SeerrCtrl is free and open source, and sponsoring helps keep it that way

## 1.4.7

### New

- **Open in SeerrCtrl from ArrCtrl.** The "Open in SeerrCtrl" button on a movie or series in [ArrCtrl](https://github.com/VoidedKN0X/ArrCtrl) now opens that movie or series straight away in SeerrCtrl, ready to request or check, instead of just starting the app. Other apps can do the same with a `seerrctrl://movie/<TMDB id>` or `seerrctrl://tv/<TMDB id>` link. Such links can only open a movie or series page; web pages can't use them

## 1.4.6

SeerrCtrl is now completely Google-free. Nothing changes in how you use it.

### Privacy

- **Emoji no longer make SeerrCtrl ask Google for a font.** A standard Android library inside the app asked Google Play services for a downloadable emoji font every time SeerrCtrl started, which could make Google Play services fetch that font from Google. This lookup is now switched off: emoji are drawn with your phone's own emoji font. On phones without Google Play services nothing changes; on other phones, emoji can look slightly different if the phone's built-in emoji font is older.
- **Checked: SeerrCtrl is Google-free.** It contains no Google Play services, Firebase, ML Kit, Google Cast or Play Core, and it doesn't load fonts or anything else from Google's servers. It also never switches server addresses by itself: it always uses the address you set up, and only you can change it.

### Changed

- **README: new Google-free line** under Requirements: works without Google Play services, contains no Google libraries that contact Google, and draws emoji with your phone's own emoji font.
- **README brought up to date with 1.4.5.** The feature list now also covers search for titles, people, keywords and studios; title pages with ratings, cast and crew, collections, recommendations and a Play button for your media server; your Watchlist and Profile; every kind of notification (your requests approved, declined, failed or available, issue replies, and new requests and issues for managers); quotas, the blocklist and logs in the admin screens; and a new "Private by default" line: the app is hidden from screenshots and recent apps unless you turn that off, lock-screen notifications hide titles and names, Approve/Decline from a notification needs the phone unlocked, and Gravatar and Plex profile pictures are off unless you turn them on. No change to the app itself.
- Tidied the changelog: removed a doubled bullet marker in the 1.4.5 notes.

## 1.4.5

Fourth security and privacy review, focused on what the app sends to sites other than your own Seerr server.

### Security

- **Studio and network logos respect Seerr's image cache.** When your Seerr admin turned on **Cache images locally**, every poster and backdrop already came through your Seerr server, but the studio and network logos on Discover were still loaded straight from TMDB. They now go through your server too
- **Notification posters respect Seerr's image cache.** When notifications were checked in the background with the app closed, the poster in a notification was always loaded straight from TMDB, even with image caching on. The background check now reads that setting from your server first
- **Profile pictures from Gravatar and Plex are off by default.** Other people's (and your own) profile pictures can be hosted by Gravatar or Plex; loading them told those sites your IP address and whose profiles you were looking at, for example on the Users and Requests screens. They now show the person's initial instead, unless you turn on **More > App settings > Profile pictures from Gravatar and Plex**. Pictures stored on your Seerr server (such as Jellyfin and Emby users' pictures) still load as before
- **Switching usage stats off takes effect straight away.** Turning off **App settings > Usage stats** now also throws away any stats still waiting to be sent and stops one being sent at that moment, and switching them on again starts a new random session

### Changed

- **Usage stats share less.** A request no longer says whether the advanced options were used or whether it came from a title or a collection, so the stats match exactly what the README promises: movie or series, and 4K or not
- **The README lists the other servers the app talks to:** TMDB's image server (unless your Seerr admin turned on image caching), plex.tv while signing in with Plex, and Gravatar and Plex for profile pictures if you turn them on
- **All Ctrl apps in the README.** The README's Ctrl series table now lists all 14 apps. New in the table: [ArrCtrl](https://github.com/VoidedKN0X/ArrCtrl) (Radarr, Sonarr, Prowlarr, Bazarr, qBittorrent, autobrr and Cleanuparr in one app), [PaperCtrl](https://github.com/VoidedKN0X/PaperCtrl) (scan and browse documents on Paperless-ngx), [ProxCtrl](https://github.com/VoidedKN0X/ProxCtrl) (manage your Proxmox VE server) and [TrueCtrl](https://github.com/VoidedKN0X/TrueCtrl) (monitor and manage your TrueNAS server). Every app in the table is also in the [CtrlF-Droid repo](https://voidedkn0x.github.io/CtrlF-Droid/) for automatic updates.

## 1.4.4

### New

- **Optional anonymous usage stats.** After you sign in, SeerrCtrl asks once whether you'd like to share anonymous usage stats. Nothing is sent unless you tap **Share stats**, and you can switch it on or off any time in **More > App settings > Usage stats**
- **What's shared:** which screens and tabs you open (for example "Discover", "movie" or "Requests", never which movie, series, person or user), whether you request a movie or a series and whether in 4K, whether you approve or decline requests and how (button, swipe or notification), that you searched and which kind of search (all, keywords or studios), the app version, Android version, phone model, language, phone or tablet, and your theme setting
- **What's never shared:** your server address, username, passwords, which titles you request, approve or search for, what you type, TMDB or request IDs, or any ID that follows you between sessions. Each session gets a new random ID, and stats from before and after you switch them off and on again aren't linked
- **Where it goes:** to VKNXWorks' own self-hosted server (Aptabase, over HTTPS only), not to Google or any analytics company. Failed sends are dropped, never saved for later. Builds you make from source can't send stats at all, and the setting doesn't appear in them

### Changed

- **PrintCtrl in the Ctrl series list.** The README's table of Ctrl apps now includes [PrintCtrl](https://github.com/VoidedKN0X/PrintCtrl), the app for Bambu Lab printers through a self-hosted Bambuddy server, and Spoolman spools.
- The README has a new **Usage stats** section listing exactly what's collected

## 1.4.3

### Security

- Approve/Decline buttons on a "new request" notification now only work for the sign-in that posted them. Signing out cancels them for good, even if another app (for example one allowed to read your notifications) kept a copy of the button, so it can never approve or decline with an account you sign in to later
- "Forgot PIN? Log out" on the lock screen now leaves your account's screens immediately, instead of showing them for a few seconds while SeerrCtrl tells the server you've signed out

## 1.4.2

### Security

- Fingerprint unlock is now tied to a key in the phone's secure hardware that only a real fingerprint match can use, so a faked "success" can't open the app. Adding a new fingerprint to the phone turns fingerprint unlock off until you confirm it again. If you used fingerprint unlock before, the app asks for your PIN once; turn "Unlock with fingerprint" back on in App settings
- The wait after too many wrong PINs can no longer be skipped by changing the phone's date or time, and it carries on after a restart
- Wrong PINs typed when changing or turning off the PIN now count towards the same wait as on the lock screen
- Logging out (or your session ending) now removes SeerrCtrl's notifications, so their Approve/Decline buttons can't act on a later sign-in, stops all background checks, and clears cached posters, avatars and title details from the phone
- Approve/Decline from a notification does nothing if you've signed out since it arrived
- Account settings (passwords, Pushbullet and Pushover tokens) are always hidden from screenshots and the recent-apps screen, like server settings
- Password fields in account settings and "Create local user" use a password keyboard, so the keyboard doesn't learn or suggest what you type
- Links from the server (play, trailer, ratings, Radarr/Sonarr pages, "Forgot password?") only open if they're normal web addresses (http or https); anything else is ignored

### Fixed

- Tapping Back (or a list item) quickly several times in a row could close one screen too many and leave a black screen. Repeated taps while a screen is still opening or closing are now ignored, and the first screen is never closed
- Saving or deleting a Radarr/Sonarr server, an issue or a user no longer closes an extra screen if you had already gone back
- Plex sign-in no longer stalls when plex.tv hands out a very large sign-in number

## 1.4.1

- Version numbers are now plain, with no build number on the end, and a new version only comes out when something in the app actually changes. Nothing else in the app has changed.

## 1.4.0

- New app icon in the Ctrl series keycap style (like JellyCtrl and NaviCtrl): a looking glass on the key face in lavender, with matching themed and notification icons

## 1.3.1

- Security hardening:
  - Self-signed certificates are now trusted by fingerprint: you confirm the server's SHA-256 once and only that certificate is accepted, only for your server. If you had the option on, the app asks you to confirm the fingerprint
  - Addresses without `https://` try https first; plain http is only used after a warning that it's unencrypted, and a "Not encrypted (HTTP)" note shows in App settings
  - The session cookie is only sent to your exact server (scheme, host and port), also across redirects; plex.tv and image hosts must use https
  - Approve/Decline from a notification needs the phone unlocked; titles, names and comments are hidden on the lock screen
  - "Hide content in screenshots & recents" works without an app PIN and is on by default; server settings screens are always hidden
  - Passwords, tokens and webhook URLs in server notification settings are masked
  - Notification links can't be faked by other apps; nothing is included in backups or device transfers
  - Fingerprint unlock uses strong biometrics only (biometric 1.2.0-alpha05)
  - CI: releases are never debug-signed, actions pinned to commits, release published from a separate least-privilege job

## 1.3.0

- Floating tab bar: on phones the bottom bar is now a frosted-glass island that blurs the content scrolling behind it, with a selection bubble that springs between tabs

## 1.2.0

- New app icon: an eye with a looking glass for a pupil, in Seerr's indigo, with a matching themed (monochrome) icon and notification icon

## 1.1.2

- Fixed the "Recently changed" chip wrapping onto four lines on the Requests tab; filter rows on Requests, Issues and Search now scroll sideways

## 1.1.1

- Much smaller app: release builds are now shrunk and optimised (R8 + resource shrinking)

## 1.1.0

- **Notifications**: your requests approved, declined, failed or available; new requests to approve with Approve/Decline buttons right in the notification; new issues, and replies or fixes on issues you reported. Choose what you get and how often (15 min–1 h) in App settings, where you can also let the app run in the background so ColorOS doesn't delay checks
- **Swipe to approve or decline**: swipe a pending request right to approve, left to decline
- **Upcoming calendar** (More → Upcoming): month view and list of cinema, digital and disc releases and new episodes for your requests, everyone's requests or your watchlist; add any date to your phone's calendar
- **Tablets and foldables**: side navigation rail on wide screens; from 700 dp the tabs stay on the left and details open on the right, split along the hinge on foldables
- Signing values can be repository variables or secrets

## 1.0.0

First release.

- Sign in with Jellyfin/Emby (and Quick Connect), Plex, or a Seerr account
- Discover sliders, browse with filters, search
- Movie and series pages with requests (seasons, 4K, advanced options), trailers, play links, issues, watchlist, ratings, seasons and episodes, cast, collections
- Requests and issues tabs with approve/decline, comments and resolving
- Profiles, watchlists, account settings, notification settings
- Admin: users and permissions, server settings, services, notifications, discover sliders, jobs and caches, logs, override rules, blocklist
- App lock, Material You, pure black theme
