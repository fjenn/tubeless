# dmgbuild settings for the Tubeless installer window (packaging/macos/sign-dmg.sh):
#   dmgbuild -s settings.py -D app=/path/Tubeless.app -D dir=packaging/macos/dmg "Tubeless" out.dmg
# The look lives in background.tiff / volume.icns (render.sh makes them from the HTML beside this file).
import os.path

# dmgbuild runs this file without __file__: -D dir=<this folder> says where the pictures are
application = defines.get("app", "Tubeless.app")  # noqa: F821 (dmgbuild provides `defines`)
here = defines.get("dir", os.getcwd())  # noqa: F821
appname = os.path.basename(application)

format = "UDZO"
filesystem = "HFS+"
files = [application]
symlinks = {"Applications": "/Applications"}
icon = os.path.join(here, "volume.icns")
background = os.path.join(here, "background.tiff")
window_rect = ((200, 140), (660, 428))  # 400 of content + the title bar
default_view = "icon-view"
show_status_bar = False
show_tab_view = False
show_toolbar = False
show_pathbar = False
show_sidebar = False
icon_size = 128
text_size = 13
icon_locations = {appname: (180, 215), "Applications": (480, 215)}
arrange_by = None
hide_extension = [appname]
