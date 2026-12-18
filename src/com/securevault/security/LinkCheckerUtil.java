
package com.securevault.security;

import java.net.URI;
import java.net.HttpURLConnection;
import java.net.URL;

public class LinkCheckerUtil {

    public static String checkLink(String link) {

        HttpURLConnection connection = null;

        try {

            URI uri = URI.create(link.trim());

            String scheme = uri.getScheme();

            if (scheme == null ||
                    !(scheme.equalsIgnoreCase("http")
                    || scheme.equalsIgnoreCase("https"))
                    || uri.getHost() == null) {

                return "Invalid URL";
            }

            URL url = uri.toURL();

            connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setInstanceFollowRedirects(true);

            int responseCode = connection.getResponseCode();

            if (responseCode >= 200 && responseCode < 400) {
                return "Reachable - HTTP " + responseCode;
            }

            return "Not successful - HTTP " + responseCode;

        } catch (Exception e) {

            return "Unreachable - " + e.getClass().getSimpleName();

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
