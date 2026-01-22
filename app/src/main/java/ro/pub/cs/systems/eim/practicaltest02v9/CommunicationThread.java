package ro.pub.cs.systems.eim.practicaltest02v9;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.HashMap;


import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class CommunicationThread extends Thread {

    private ServerThread serverThread;
    private Socket socket;

    public CommunicationThread(ServerThread serverThread, Socket socket) {
        this.serverThread = serverThread;
        this.socket = socket;
    }

    @Override
    public void run() {
        if (socket == null) {
            Log.e(Constants.TAG, "[COMMUNICATION THREAD] Socket is null!");
            return;
        }
        try {
            String result = null;

            BufferedReader bufferedReader = Utilities.getReader(socket);
            PrintWriter printWriter = Utilities.getWriter(socket);
            if (bufferedReader == null || printWriter == null) {
                Log.e(Constants.TAG, "[COMMUNICATION THREAD] Buffered Reader / Print Writer are null!");
                return;
            }
            Log.i(Constants.TAG, "[COMMUNICATION THREAD] Waiting for parameters from client (word / min letters!");
            // Read word
            String word = bufferedReader.readLine().trim();
            if (word == null || word.isEmpty()) {
                Log.e(Constants.TAG, "[COMMUNICATION THREAD] Error receiving parameters from client (word / min letters type!");
                return;
            }

            // Read min letters
            String min_letters = bufferedReader.readLine().trim();
            if (min_letters == null || min_letters.isEmpty()) {
                Log.e(Constants.TAG, "[COMMUNICATION THREAD] Error receiving parameters from client (min letters!");
                return;
            }

            // Send request to anagramica site

            Log.i(Constants.TAG, "[COMMUNICATION THREAD] Getting the information from the webservice.");

            String pageSourceCode = "";
            String query = Constants.URL;

            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder()
                    .url(query)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                pageSourceCode = response.body().string();
            }


            if (pageSourceCode == null) {
                Log.e(Constants.TAG, "[COMMUNICATION THREAD] Error getting the information from the webservice!");
                return;
            } else
                Log.i(Constants.TAG, "Response: " + pageSourceCode);

            // Parse response
            JSONArray jsonArray = new JSONArray(pageSourceCode);

            // Set result to json array
            result = jsonArray.toString();




            printWriter.println(result);
            printWriter.flush();
            Log.i(Constants.TAG, "[COMMUNICATION THREAD] Sending result to client!");
        } catch (IOException ioException) {
            Log.e(Constants.TAG, "[COMMUNICATION THREAD] An exception has occurred: " + ioException.getMessage());
            if (Constants.DEBUG) {
                ioException.printStackTrace();
            }
        } catch (JSONException jsonException) {
            Log.e(Constants.TAG, "[COMMUNICATION THREAD] An exception has occurred: " + jsonException.getMessage());
            if (Constants.DEBUG) {
                jsonException.printStackTrace();
            }
        } finally {
            if (socket != null) {
                try {
                    socket.close();
                } catch (IOException ioException) {
                    Log.e(Constants.TAG, "[COMMUNICATION THREAD] An exception has occurred: " + ioException.getMessage());
                    if (Constants.DEBUG) {
                        ioException.printStackTrace();
                    }
                }
            }
        }
    }

}
