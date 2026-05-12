package com.globalx.ims.util;

public class EmailTemplateBuilder {

    public static String buildTemplate(String title, String message, String status, int incidentId) {

        String logoUrl = "https://i.ibb.co/mV8S38J8/logo.jpg"; //   LOGO

        String loginUrl = "http://localhost:5500/login.html"; // LOGIN PAGE URL

        return """
        <div style="font-family: Arial; background:#f4f6f9; padding:20px;">
            
            <div style="max-width:600px; margin:auto; background:#ffffff; border-radius:10px; overflow:hidden; box-shadow:0 2px 10px rgba(0,0,0,0.1);">

                <!-- HEADER -->
                <div style="background:#272829; text-align:center; padding:15px;">
                    <img src="%s" style="height:40px;">
                </div>

                <!-- BODY -->
                <div style="padding:20px;">
                    <h3>%s</h3>

                    <p style="line-height:1.6;">%s</p>

                    <div style="background:#f1f1f1; padding:10px; border-radius:5px;">
                        <b>Status:</b> %s <br>
                        <b>Incident ID:</b> %d
                    </div>

                    <div style="text-align:center; margin-top:20px;">
                        <a href="%s"
                           style="background:#dc3545; color:white; padding:10px 18px; text-decoration:none; border-radius:5px; font-weight:bold;">
                            View Incident
                        </a>
                    </div>

                </div>

                <!-- FOOTER -->
                <div style="background:#272829; color:#ccc; text-align:center; padding:10px;">
                    © RESOLVEX IMS
                </div>

            </div>
        </div>
        """.formatted(logoUrl, title, message, status, incidentId, loginUrl);
    }
}