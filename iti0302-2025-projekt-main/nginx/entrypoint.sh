#!/bin/sh
set -e

nginx -g "daemon off;" &
NGINX_PID=$!

if [ -n "$DOMAIN" ]; then
    echo "Domain specified: $DOMAIN. Setting up SSL..."

    sleep 5

    if [ ! -f "/etc/letsencrypt/live/$DOMAIN/fullchain.pem" ]; then
        echo "Obtaining SSL certificate for $DOMAIN..."
        certbot --nginx \
            --non-interactive \
            --agree-tos \
            --email "${CERTBOT_EMAIL:-admin@$DOMAIN}" \
            --domains "$DOMAIN" \
            --redirect || echo "Failed to obtain certificate"
    else
        echo "Certificate already exists for $DOMAIN"
    fi

    echo "0 0,12 * * * certbot renew --nginx --quiet" > /etc/crontabs/root
    crond

    echo "SSL setup complete"
else
    echo "No domain specified. Running in HTTP-only mode."
fi

wait $NGINX_PID