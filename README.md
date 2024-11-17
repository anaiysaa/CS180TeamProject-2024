# README

## How to compile and run
_javac_ all existing files and then run Main.java to start the server if you want to run any txt files, otherwise
our tests run as is.

## Submission

Shay Manor - Submitted Vocareum workspace

## Project Description


Server:
The client class represents a new connection to the server. Anytime a device connects to the server it is initiated.
with a socket. Any time a device connects to the server it is then added to client.java and is processed. The client class uses the 
DatabaseReader class to initialize a database that runs methods to add users and send/delete messages. It also has its own test file. 

DatabaseReader:
The databaseReader has many methods in order to store and output txt files and arraylists using the Message and User classes. The read methods take in a txt files and add
each user or message to an arrayList. This array list can be written out with the write methods to different txt files.
Add user and add message methods have been implemented to allow new user registration and update the message list when new messages are sent.
A delete message method has also been implemented to take in a message ID and find a matching message to delete it. 
Message Ids are tracked using a static atomic integer allowing a new ID for each message ever sent. Several overloaded add
methods have been implemented to account for different possible inputs. It also has a connected test file. New support for photo
messaging has been implemented into this method using encode and decode photo methods.

Message:
The message class creates a message object which contains a unique message ID, a reader, a sender, and a message. The unique ID is based on the
database reader's static atomic integer that updates everytime a new message is sent. A toString method is present
in order to correctly print information contained in the message. Class relation includes the databaseReader (previously explained)
and its test file. This method has been updated to include getter and setter methods for photo data and encode and decode methods

User:
Makes a user object with an profile picture image, a username, a password, a friends list, and a blocked list. Similar to the message class
this class has a toString for outputs and constructors for object creation. Relations included its test case and the databaseReader. 
Has been updated with previously mentioned photo support methods and a IsBlocked boolean method which gets whether a user is blocked.

DatabaseReaderTests:
Tests the constructor to ensure that the DatabaseReader is made correctly and then runs tests on every method to ensure the correct
output is being returned. If not messages are made for corresponding issues in the output. The file relates to the DatabaseReader file as
it is the test for it.

MessageTests:
Tests the constructor, the getter and setter methods and the output to ensure every part of this class is being handled as expected.
If any part of these tests fail a respected message is displayed. 

UserTests:
Tests the constructor, the getter and setter methods, add blocked user method, add friend method, and each output to ensure every part of this class is being handled as expected.
If any part of these tests fail a respected message is displayed.

Interfaces: 
All classes have a connected interface that established expected fields and methods
- DatabaseReaderInterface
- MessageInterface
- UserInterface
- Server Interface
- ClientInterface