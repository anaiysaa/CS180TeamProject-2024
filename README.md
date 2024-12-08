# README

## How to compile and run

_javac_ all existing files. Run Server.java and then MainFrame.java to run program GUI and connect to server. All tests
run in test files.

## Submission

Shay Manor - Submitted Code Vocareum workspace
Anaiysaa Deswal - Submitted Presentation and Report

## Project Description


Server:
The server implements runnable so everytime a new client connects they are sent on their own thread to access the
database. Server uses a singular static database object to run one database that all client threads connect to. 
Based on commands sent from client, it searches, updates, and sends information back from database.

Client: 
The client allows a user to connect and send information to the server. All commands have been coded as methods
and are used called by different GUI pannels to get/send/display information. Client is initalized and connected
when a user starts the MainFrame.


DatabaseReader:
The databaseReader has many methods in order to store and output txt files and arraylists using the Message and User
classes. The read methods take in a txt files and add
each user or message to an arrayList. This array list can be written out with the write methods to different txt files.
Add user and add message methods have been implemented to allow new user registration and update the message list when
new messages are sent.

A delete message method has also been implemented to take in a message ID and find a matching message to delete it.
Message Ids are tracked using a static atomic integer allowing a new ID for each message ever sent. Several overloaded
add methods have been implemented to account for different possible inputs. It also has a connected test file. New support
for photo messaging has been implemented into this method using encode and decode photo methods.
The readMessages method has also been updated based on phase 1 grading to not read messages if the receiver
has blocked the sender. The method does not check if the receiver and sender are friends, instead that will be checked in the GUI 
and display messages differently, but still read the message even if they are not friends (similar to instagram).

Message:
The message class creates a message object which contains a unique message ID, a reader, a sender, a message, and potentially
a photo. The unique ID is based on the database reader's static atomic integer that updates everytime a new message is sent. A toString method is present
in order to correctly print information contained in the message. Class relation includes the databaseReader (previously
explained) and its test file. This method has been updated to include getter and setter methods for photo data and encode and
decode methods. When a message encodes data, it can be passed in as either an encoded string
of a byte[] array that is then encoded. If a message doesn't have a photo it stores a string "None", that will
be used to ignore photo display in the GUI.

User:
Makes a user object with a profile picture image, a username, a password, a friends list, and a blocked list. Similar
to the message class this class has a toString for outputs and constructors for object creation. Relations included its test case and the
databaseReader. It has been updated with previously mentioned photo encoding/decoding support methods which store user profile
pictures or "None"/null if a user has no selected profile picture. If there is no selected profile picture, in the GUI phase
it will display a default picture.


Tests: 
All phase 1 and 2 (non GUI classes) have implemented test files
- DatabaseReaderTests:
    Tests the constructor to ensure that the DatabaseReader is made correctly and then runs tests on every method to ensure
    the correct
    output is being returned. If not messages are made for corresponding issues in the output. The file relates to the
    DatabaseReader file as it is the test for it.

- MessageTests:
    Tests the constructor, the getter and setter methods and the output to ensure every part of this class is being handled
    as expected.
    If any part of these tests fail a respected message is displayed.

- UserTests:
     Tests the constructor, the getter and setter methods, add blocked user method, add friend method, and each output to
     ensure every part of this class is being handled as expected. 
     If any part of these tests fail a respected message is displayed.

- ClientTests:
    Tests Client connection to server as well as basic commands and how they would work when
    information is sent to server.

Interfaces:
All (non GUI) classes have a connected interface that established expected fields and methods

- DatabaseReaderInterface
- MessageInterface
- UserInterface
- Server Interface
- ClientInterface
- GUI Info:

GUI Design:
- MainFrame:
    The main frame runs all of our panels and allows for a smooth switch between panels to connect each aspect 
    of the GUI. The Main frame also creates the client object that then connects to server and is sent on its own thread. 
    The main frame starts the program on the AuthPanel

- AuthPanel:
    The AuthPanel is the first panel of the GUI, prompting users to enter a username/password, then click either the login
    button or register button to create an account or log in to an existing on. The panel will also return an error message
    if the user's password is incorrect, and prompt them to try again or register if the account does not exist.

- MainPanel/ViewUser/MessageUserbar:
  When successfully logged in, the MainFrame switches to the main panel, which displays other user profiles (ViewUser panel),
    their messages and their friend status. We chose to implement a main menu bar at the top, where users can alter their display by selecting
    whether they want to only see messages from friends, or if they want to see messages from everyone. The top menu bar also
    has a button that switches to the profile display page as well as an exit button. The top menu also has a search bar, allowing
    users to search and message new users. 
    The main display of the panel shows user profile bars (made as MessageUserBars), placing friends at the top and non-friended profile messages at the bottom.
    Blocked users are not displayed and do not popup regardless of the 'friend only / show everyone' toggle or search. These bars also have buttons to add, remove, block, or view the user profile, allowing for a streamlined easy way to 
    change who you want displayed on your main page. Pressing the middle button that displays the last sent message from 
    a profile opens up the message panel

- MessagesPanel:
  The message panel displays the username and profile picture of the person you are chatting with. We also implemented a 
    scrollable chat log display, where users can scroll back to see past messages, press the x button next to messages to delete
    them, and send messages with the bottom bar. The bottom bar has a text box and send button to send messages. The GUI checks
    for updates every 2 seconds, so it immediately displays any new sent and received messages. It does the same for photo messages
    sent with the upload photo button. We also implemented confirmation panels along with the upload photo button and delete buttons.
    Users can also use the back button to return to the mainPanel, or exit with the x button

- ProfilePanel/FriendPanel/BlockPanel: 
     Going back to the mainframe you can go to the profile panel which displays profile information, including profile pictures, 
       username, and password. This panel also has friend and block buttons, that open their respective panels and display
       lists of users in those arrays and allowing for unblocking and unfriending. There is also an upload photo button, 
        which allows users to upload their own personal profile photo, replacing the default picture displayed.