FROM nginx:alpine

RUN apk add --no-cache certbot python3 py3-pip && \
    pip3 install certbot-nginx --break-system-packages

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY entrypoint.sh /entrypoint.sh

RUN chmod +x /entrypoint.sh

ENTRYPOINT ["/entrypoint.sh"]
CMD ["nginx", "-g", "daemon off;"]