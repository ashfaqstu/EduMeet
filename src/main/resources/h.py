import websocket
import uuid
import json
import urllib.request
import urllib.parse
import sys

server_address = "127.0.0.1:8188"
client_id = "ash"

def queue_prompt(prompt):
    p = {"prompt": prompt, "client_id": client_id}
    data = json.dumps(p).encode('utf-8')
    req = urllib.request.Request("http://{}/prompt".format(server_address), data=data)
    return json.loads(urllib.request.urlopen(req).read())

def get_history(prompt_id):
    with urllib.request.urlopen("http://{}/history/{}".format(server_address, prompt_id)) as response:
        return json.loads(response.read())

def get_images(ws, prompt):
    prompt_id = queue_prompt(prompt)['prompt_id']
    output_images = {}
    current_node = ""
    while True:
        out = ws.recv()
        if isinstance(out, str):
            message = json.loads(out)
            if message['type'] == 'executing':
                data = message['data']
                if data['prompt_id'] == prompt_id:
                    if data['node'] is None:
                        break  # Execution is done
                    else:
                        current_node = data['node']
        else:
            if current_node == 'save_image_websocket_node':
                images_output = output_images.get(current_node, [])
                images_output.append(out[8:])  # Skip the first 8 bytes (WebSocket frame header)
                output_images[current_node] = images_output

    return output_images

def main():
    # Read the prompt JSON from stdin (passed from Java)
    prompt_json = sys.stdin.read()

    try:
        prompt = json.loads(prompt_json)
    except json.JSONDecodeError as e:
        print(f"Error decoding JSON: {e}", file=sys.stderr)
        sys.exit(1)

    ws = websocket.WebSocket()
    try:
        ws.connect("ws://{}/ws?clientId={}".format(server_address, client_id))
        images = get_images(ws, prompt)

        # Return the first image to Java via stdout
        for node_id in images:
            for image_data in images[node_id]:
                # Write the binary image data to stdout
                sys.stdout.buffer.write(image_data)
                sys.stdout.flush()
                break  # Only return the first image
            break

    except Exception as e:
        print(f"Error during image generation: {e}", file=sys.stderr)
        sys.exit(1)
    finally:
        ws.close()

if __name__ == "__main__":
    main()