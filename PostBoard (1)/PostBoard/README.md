# PostBoard
## Supabase (once)
New project. SQL Editor, run:

    insert into storage.buckets (id,name,public) values ('ig','ig',true);
    create policy ig_add on storage.objects for insert to anon with check (bucket_id='ig');
    create policy ig_see on storage.objects for select to anon using (bucket_id='ig');
    create policy ig_upd on storage.objects for update to anon using (bucket_id='ig');

Copy Project URL and anon key. Keep anon key private.

## APK
Upload ALL files (including .github) to GitHub repo. Actions > APK > download PostBoard artifact.

## Use
1. Laptop: open web/index.html. Images, Copy caption request, paste captions, Upload. Copy sync link.
2. Phone: paste link, Sync. Enable keyboard.
3. Share post. Tap caption field, switch keyboard, Paste caption. Add music, publish. Done.
