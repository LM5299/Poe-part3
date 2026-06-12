using System;
using System.Text.RegularExpressions;

{
    public class Login
    {
        public string Username  get; private set; 
        public string Password  get; private set; 
        public string FirstName  get; set; 
        public string LastName  get set; 

        public bool CheckUserName(string username)
        {
            return username.Contains("_") && username.Length <= 5;
        }

        public bool CheckPasswordComplexity(string password)
        {
            if (password.Length < 8) return false;
            bool hasCapital = Regex.IsMatch(password, "[A-Z]");
            bool hasNumber = Regex.IsMatch(password, "[0-9]");
            bool hasSpecial = Regex.IsMatch(password, "[^a-zA-Z0-9]");
            return hasCapital && hasNumber && hasSpecial;
        }

        public string RegisterUser(string username, string password, string firstName, string lastName)
        {
            if (!CheckUserName(username))
                return "Username is not correctly formatted; please ensure that your username contains an underscore and is no more than five characters in length.";

            if (!CheckPasswordComplexity(password))
                return "Password is not correctly formatted; please ensure that the password contains at least eight characters, a capital letter, a number, and a special character.";

            this.Username = username;
            this.Password = password;
            this.FirstName = firstName;
            this.LastName = lastName;
            return "Username successfully captured.\nPassword successfully captured.";
        }

        public bool LoginUser(string username, string password)
        {
            return username == this.Username && password == this.Password;
        }

        public string ReturnLoginStatus(string username, string password)
        {
            if (LoginUser(username, password))
                return $"Welcome {FirstName}, {LastName} it is great to see you again.";
            else
                return "Username or password incorrect, please try again.";
        }
    }
}





using System;
using System.Collections.Generic;
using System.Text.RegularExpressions;

namespace QuickChat
{
    public class Message
    {
        public string MessageID { get; set; }
        public string MessageHash { get; set; }
        public string Recipient { get; set; }
        public string MessageText { get; set; }
        public string Status { get; set; } // Sent, Stored, Disregarded

        private static int messageCounter = 0;

        public Message(string recipient, string messageText)
        {
            Recipient = recipient;
            MessageText = messageText;
            messageCounter++;

            // Generate 10-digit Message ID
            MessageID = new Random().Next(1000000, 1999999).ToString();

            // Generate Message Hash: 00:0:HITHANKS format
            MessageHash = GenerateHash();
        }

        public bool CheckMessageID()
        {
            return MessageID.Length <= 10;
        }

        public string CheckRecipientCell()
        {
            // Must start with + and be <= 10 chars after +
            if (Recipient.StartsWith("+") && Recipient.Length <= 13 && Recipient.Length >= 11)
                return "Cell phone number successfully captured.";
            return "Cell phone number incorrectly formatted or does not contain international code.";
        }

        public string SentMessage()
        {
            if (MessageText.Length > 250)
                return "Please enter a message of less than 250 characters.";
            return "Message sent";
        }

        private string GenerateHash()
        {
            string[] words = MessageText.Split(' ', StringSplitOptions.RemoveEmptyEntries);
            string firstWord = words.Length > 0? words[0] : "";
            string lastWord = words.Length > 1? words[words.Length - 1] : firstWord;

            string hash = $"{MessageID.Substring(0,2)}:{messageCounter}:{firstWord}{lastWord}";
            return hash.ToUpper();
        }

        public static string PrintMessages(List<Message> messages)
        {
            string result = "";
            foreach (var m in messages)
            {
                result += $"Message ID: {m.MessageID}\n";
                result += $"Message Hash: {m.MessageHash}\n";
                result += $"Recipient: {m.Recipient}\n";
                result += $"Message: {m.MessageText}\n";
                result += $"Status: {m.Status}\n\n";
            }
            return result;
        }

        public static int ReturnTotalMessages(List<Message> messages)
        {
            return messages.FindAll(m => m.Status == "Sent").Count;
        }
    }
}









using System;
using System.Collections.Generic;
using System.IO;
using System.Text.Json;

namespace QuickChat
{
    class Program
    {
        static List<Message> sentMessages = new List<Message>();
        static List<Message> storedMessages = new List<Message>();
        static Login login = new Login();

        static void Main(string[] args)
        {
            Console.WriteLine("Welcome to QuickChat.");

            // Registration
            Console.WriteLine("\n=== Registration ===");
            Console.Write("Enter first name: ");
            login.FirstName = Console.ReadLine();
            Console.Write("Enter last name: ");
            login.LastName = Console.ReadLine();
            Console.Write("Enter username (max 5 chars, must include _): ");
            string username = Console.ReadLine();
            Console.Write("Enter password (min 8 chars, 1 capital, 1 number, 1 special): ");
            string password = Console.ReadLine();

            string regResult = login.RegisterUser(username, password, login.FirstName, login.LastName);
            Console.WriteLine(regResult);

            if (!regResult.Contains("successfully")) return;

            // Login
            Console.WriteLine("\n=== Login ===");
            Console.Write("Enter username: ");
            string loginUser = Console.ReadLine();
            Console.Write("Enter password: ");
            string loginPass = Console.ReadLine();

            string loginResult = login.ReturnLoginStatus(loginUser, loginPass);
            Console.WriteLine(loginResult);

            if (!login.LoginUser(loginUser, loginPass)) return;

            // Main Menu
            Console.Write("How many messages do you want to enter? ");
            int numMessages = int.Parse(Console.ReadLine());

            for (int i = 0; i < numMessages; i++)
            {
                Console.WriteLine($"\n--- Message {i+1} of {numMessages} ---");
                Console.Write("Enter recipient cell number (+27XXXXXXXXX): ");
                string recipient = Console.ReadLine();
                Console.Write("Enter message: ");
                string msgText = Console.ReadLine();

                Message msg = new Message(recipient, msgText);
                string cellCheck = msg.CheckRecipientCell();
                Console.WriteLine(cellCheck);

                if (!cellCheck.Contains("successfully")) continue;

                string sendCheck = msg.SentMessage();
                Console.WriteLine(sendCheck);

                if (sendCheck.Contains("less than 250")) continue;

                Console.WriteLine("Choose: 1. Send 2. Disregard 3. Store");
                string choice = Console.ReadLine();

                if (choice == "1")
                {
                    msg.Status = "Sent";
                    sentMessages.Add(msg);
                    Console.WriteLine("Message successfully sent");
                }
                else if (choice == "2")
                {
                    msg.Status = "Disregarded";
                    Console.WriteLine("Press 0 to delete the message");
                    Console.ReadLine();
                    Console.WriteLine("Message deleted");
                }
                else if (choice == "3")
                {
                    msg.Status = "Stored";
                    storedMessages.Add(msg);
                    StoreMessage(msg);
                    Console.WriteLine("Message successfully stored");
                }

                Console.WriteLine($"\n--- Message Details ---");
                Console.WriteLine($"Message ID: {msg.MessageID}");
                Console.WriteLine($"Message Hash: {msg.MessageHash}");
                Console.WriteLine($"Recipient: {msg.Recipient}");
                Console.WriteLine($"Message: {msg.MessageText}");
            }

            Console.WriteLine("\n=== Main Menu ===");
            while (true)
            {
                Console.WriteLine("1. Send Messages");
                Console.WriteLine("2. Show recently sent messages");
                Console.WriteLine("3. Quit");
                Console.Write("Choose option: ");
                string option = Console.ReadLine();

                if (option == "1")
                {
                    Console.WriteLine("Enter recipient and message to send another message.");
                }
                else if (option == "2")
                {
                    Console.WriteLine("Coming Soon.");
                }
                else if (option == "3")
                {
                    Console.WriteLine($"Total messages sent: {Message.ReturnTotalMessages(sentMessages)}");
                    Console.WriteLine(Message.PrintMessages(sentMessages));
                    break;
                }
            }
        }

        static void StoreMessage(Message msg)
        {
            string json = JsonSerializer.Serialize(msg);
            File.AppendAllText("messages.json", json + Environment.NewLine);
        }
    }
}