-- India release snapshot, 28 December 2026. Film credits and sources in frontend/CREDITS.md.
-- Scores start at zero. Previous film reviews and saved items keep their original IDs.
insert into movies(sample_screen, art, title, language, genre, minutes, certificate,
                   released_on, director, story, actors, poster, backdrop, trailer, portraits)
values
  (1, 1, 'King', 'Hindi', 'Action, Thriller', 188, 'UA 16+', '2026-12-24', 'Siddharth Anand',
   'After fifteen years behind bars, King gets a chance to start over. A young woman named Mahek pulls him back into the world he left behind.',
   'Shah Rukh Khan, Deepika Padukone, Suhana Khan, Rani Mukerji, Anil Kapoor, Abhishek Bachchan',
   'https://cdn.district.in/movies-assets/images/cinema/king-3-05aeefb0-fb67-11f1-bc55-f95505ccf23e.jpg?im=Resize,width=400',
   'https://cdn.district.in/movies-assets/images/cinema/king-9f954120-f85a-11f1-9f7a-ed15fc11fa91.jpg',
   'ICA0FzFn1eE',
   '{"Shah Rukh Khan":"https://assetscdn1.paytm.com/images/cinema/shahrukhkhan41596116759-2c3de590-8ea7-11ed-8f1a-3b9e8afbf951.jpg?im=Resize,width=184","Deepika Padukone":"https://cdn.district.in/movies-assets/images/cinema/cast-image-200x200%20-%202026-12-14T220355.655-2dff2e00-f7dc-11f1-b494-956652736236.png?im=Resize,width=184","Suhana Khan":"https://cdn.district.in/movies-assets/images/cinema/suha-3ee1e0c0-f9b6-11f0-9ac5-d78ee093d487.jpg?im=Resize,width=184","Rani Mukerji":"https://cdn.district.in/movies-assets/images/cinema/rani-03323690-9971-11ed-8092-a9deecfa7463.jpg?im=Resize,width=184","Anil Kapoor":"https://assetscdn1.paytm.com/images/cinema/anil-0bbce8b0-e03d-11ed-854b-13a7efeb6ef9.jpg?im=Resize,width=184","Abhishek Bachchan":"https://cdn.district.in/movies-assets/images/cinema/cast-image-200x200%20-%202026-12-14T220713.364-ac57ff70-f7dc-11f1-82ac-25109df77b37.png?im=Resize,width=184"}'),
  (2, 2, 'Avengers: Doomsday', 'English', 'Superhero, Action, Adventure', 150, 'UA 13+', '2026-12-17', 'Anthony Russo, Joe Russo',
   'Doctor Doom puts entire universes on a collision course. The Avengers have to find allies among heroes who have never fought by their side.',
   'Robert Downey Jr., Chris Hemsworth, Chris Evans, Tom Hiddleston, Pedro Pascal, Paul Rudd',
   'https://cdn.district.in/movies-assets/images/cinema/avenger-%20(1)-3e6ab470-d6ae-11f1-9d08-63dbb7fa7e8c.jpg?im=Resize,width=400',
   'https://cdn.district.in/movies-assets/images/cinema/avenger2-8c5b4b40-e43c-11f1-aa38-896ebc50bd4c.jpg',
   '7SlptRQ_kPU',
   '{"Robert Downey Jr.":"https://cdn.district.in/movies-assets/images/cinema/cast-image-200x200%20-%202026-11-17T212329.994-11a094d0-e29f-11f1-8cc9-a5a3064e5221.png?im=Resize,width=184","Chris Hemsworth":"https://cdn.district.in/movies-assets/images/cinema/cast-image-200x200%20-%202026-11-17T211354.825-bc0a23c0-e29d-11f1-941e-25c9a1fb214b.png?im=Resize,width=184","Chris Evans":"https://cdn.district.in/movies-assets/images/cinema/cast-image-200x200%20-%202026-11-17T212129.766-c654c370-e29e-11f1-8cc9-a5a3064e5221.png?im=Resize,width=184","Tom Hiddleston":"https://assetscdn1.paytm.com/images/cinema/Stills/Thor-Ragnarok/Cast/Tom-Hiddleston.jpg?im=Resize,width=184","Pedro Pascal":"https://cdn.district.in/movies-assets/images/cinema/cast-image-200x200%20-%202026-11-17T212615.900-75ee6070-e29f-11f1-b1f1-49996e8bf5f3.png?im=Resize,width=184","Paul Rudd":"https://assetscdn1.paytm.com/images/cinema/pau-82a82ca0-9754-11ed-a04b-13c554b2cc84.jpg?im=Resize,width=184"}'),
  (3, 3, 'Eetha', 'Hindi', 'Musical, Drama', 172, 'UA 16+', '2026-12-04', 'Laxman Utekar',
   'A young performer fights for a place on the Lavani stage. Over four decades, the life she builds in the spotlight takes a toll on the people closest to her.',
   'Shraddha Kapoor, Randeep Hooda, Mohammed Zeeshan Ayyub, Siddharth Jadhav, Ishtiyak Khan, Akshara Singh',
   'https://cdn.district.in/movies-assets/images/cinema/eetha-8a5e70b0-e7e8-11f1-b756-af9d8eac9fe6.jpg?im=Resize,width=400',
   'https://cdn.district.in/movies-assets/images/cinema/eetha-3-822cc310-e40f-11f1-bbcb-9b5ea0b72780.jpg',
   'nCa4BGy3MJ8',
   '{"Shraddha Kapoor":"https://cdn.district.in/movies-assets/images/cinema/Shraddha-Kapoor-1-8-3b9a9bf0-e273-11f0-a000-b9a15126a91a.jpg?im=Resize,width=184","Randeep Hooda":"https://assetscdn1.paytm.com/images/cinema/Crew/Baaghi-2/cast/Randeep-Hooda.jpg?im=Resize,width=184","Mohammed Zeeshan Ayyub":"https://assetscdn1.paytm.com/images/cinema/moh-18f26670-79c6-11f0-9b57-a9dda541a3eb.jpg?im=Resize,width=184","Siddharth Jadhav":"https://assetscdn1.paytm.com/images/cinema/Stills/Ye-re-ye-re-Paisa/CAst/siddharth-jadhav-.jpg?im=Resize,width=184","Ishtiyak Khan":"https://assetscdn1.paytm.com/images/cinema/IshtiyakKhan-fb4be500-f36b-11ef-81a5-378ab06394d0.jpg?im=Resize,width=184","Akshara Singh":"https://assetscdn1.paytm.com/images/cinema/akshara-singh-126ca380-4c5a-11ec-b518-a5a0be5d9ae8.jpg?im=Resize,width=184"}'),
  (4, 4, 'Dune: Part Three', 'English', 'Sci-Fi, Adventure, Action', 150, 'UA 16+', '2026-12-18', 'Denis Villeneuve',
   'Twelve years into his reign, Paul Atreides faces a conspiracy against his throne. On Arrakis, the future he can see leaves little room for the life he wants with Chani.',
   'Timothée Chalamet, Zendaya, Rebecca Ferguson, Robert Pattinson, Florence Pugh, Jason Momoa',
   'https://cdn.district.in/movies-assets/images/cinema/poster-vertical%20(21)-23da5a10-f54f-11f1-86c6-7d86ab8253b4.jpg?im=Resize,width=400',
   'https://cdn.district.in/movies-assets/images/cinema/2-c2523a40-21fc-11f1-8c50-89931fdb5ee5.jpeg',
   'bqeCyGTVJkM',
   '{"Timothée Chalamet":"https://assetscdn1.paytm.com/images/cinema/timothee-0cb65c30-e414-11ed-8b83-8735af6d695b.jpg?im=Resize,width=184","Zendaya":"https://cdn.district.in/movies-assets/images/cinema/Zendya-a37ac700-812d-11f1-954a-618691888a39.jpg?im=Resize,width=184","Rebecca Ferguson":"https://cdn.district.in/movies-assets/images/cinema/rebecca-ferguson-100617-the-snow-140388e0-faa1-11f0-8a51-017ad37bd131.png?im=Resize,width=184","Robert Pattinson":"https://assetscdn1.paytm.com/images/cinema/Robert-Pattinson-c8c02e5c-5214-4270-a393-97c11b7c85d6.jpg?im=Resize,width=184","Florence Pugh":"https://assetscdn1.paytm.com/images/cinema/Florence%20Pugh-9b5b3cd0-1437-11f0-966a-c57c0816e7a9.jpg?im=Resize,width=184","Jason Momoa":"https://assetscdn1.paytm.com/images/cinema/Jason-Momoa-665383c0-8fe7-11ed-8f1a-3b9e8afbf951.jpg?im=Resize,width=184"}'),
  (5, 5, 'Athimanoharam', 'Malayalam', 'Action, Drama, Thriller', 179, 'UA 16+', '2026-12-24', 'Tharun Moorthy',
   'A special assignment at Sabarimala tests the judgement of a police officer whose troubles at home are starting to follow him to work.',
   'Mohanlal, Meera Jasmine, Jagadish, Lalu Alex, Siddique, Binu Pappu',
   'https://cdn.district.in/movies-assets/images/cinema/_Poster-b14f2fa0-8421-11f1-b4be-190ae158312e.jpg?im=Resize,width=400',
   NULL,
   'OE0tIlx6smE',
   '{"Mohanlal":"https://cdn.district.in/movies-assets/images/cinema/cast-image-200x200%20-%202026-10-09T200628.795-e361db70-c3ee-11f1-8fbe-a7833a9be264.png?im=Resize,width=184","Meera Jasmine":"https://assetscdn1.paytm.com/images/cinema/Meera-Jasmine-e6393d7a-9f83-4260-bedd-b6c21285a6b6.jpg?im=Resize,width=184","Jagadish":"https://assetscdn1.paytm.com/images/cinema/Jagdish-b245c030-0309-11f0-b4e9-0f2eaa73988d.jpg?im=Resize,width=184","Lalu Alex":"https://assetscdn1.paytm.com/images/cinema/Lalu-Alex-1a5fa1a0-8dc6-11ee-931a-230dd0f33fac.jpg?im=Resize,width=184","Siddique":"https://assetscdn1.paytm.com/images/cinema/Siddique-a94db8a0-4b1a-11ee-9976-c32b18db04ad.jpg?im=Resize,width=184","Binu Pappu":"https://assetscdn1.paytm.com/images/cinema/Binu%20Pappu-8ffc96f0-f592-11ee-9dc0-116adb004255.jpg?im=Resize,width=184"}'),
  (6, 6, 'Irandu Vaanam', 'Tamil', 'Romance, Fantasy', 159, 'UA 13+', '2026-12-25', 'Ram Kumar',
   'Jeeva meets radio host Kayal under a borrowed identity. A curious old telephone connects two people living five years apart, giving them a second shot at the truth.',
   'Vishnu Vishal, Mamitha Baiju',
   'https://cdn.district.in/movies-assets/images/cinema/irundu-vaanam--86629df0-b8b4-11f1-a30f-d733c60f71dc.jpg?im=Resize,width=400',
   NULL,
   'elf-RA_WuOM',
   '{"Vishnu Vishal":"https://cdn.district.in/movies-assets/images/cinema/Vishnu%20Vishal%20200-cabddf60-aeff-11f0-b3dc-814b56ab3dc9.jpg?im=Resize,width=184","Mamitha Baiju":"https://cdn.district.in/movies-assets/images/cinema/mamat-a2716180-425c-11f1-80ff-6fb364bcd887.jpg?im=Resize,width=184"}'),
  (7, 7, 'Dada', 'Telugu', 'Crime, Action, Thriller', 160, 'UA 16+', '2026-12-24', 'Gopichand Malineni',
   'A Mumbai crime boss takes on a corporate syndicate. His campaign for justice threatens the very people he set out to protect.',
   'Nandamuri Balakrishna, Kajal Aggarwal, Manchu Manoj Kumar, Samuthirakani, R. Sarathkumar, Abhimanyu Singh',
   'https://cdn.district.in/movies-assets/images/cinema/dada-poster-8b4d6530-aa8a-11f1-a34f-db50dbb91d4f.jpg?im=Resize,width=400',
   NULL,
   'xxscwO4JyFQ',
   '{"Nandamuri Balakrishna":"https://assetscdn1.paytm.com/images/cinema/Crew/Nandamuri-Balakrishna.jpg?im=Resize,width=184","Kajal Aggarwal":"https://assetscdn1.paytm.com/images/cinema/Kajal-0939da70-9ae8-11ed-8092-a9deecfa7463.jpg?im=Resize,width=184","Manchu Manoj Kumar":"https://assetscdn1.paytm.com/images/cinema/machumanoj-c96ff240-e410-11ed-8b83-8735af6d695b.jpg?im=Resize,width=184","Samuthirakani":"https://assetscdn1.paytm.com/images/cinema/Samuthirakani-94bdba00-d595-11ef-bbff-d11e97b41bab.jpg?im=Resize,width=184","R. Sarathkumar":"https://cdn.district.in/movies-assets/images/cinema/sarta-ea176000-4baa-11f1-ab00-2bad8ba2a996.jpg?im=Resize,width=184","Abhimanyu Singh":"https://assetscdn1.paytm.com/images/cinema/abhinman-2dfcd4a0-e40f-11ed-8b83-8735af6d695b.jpg?im=Resize,width=184"}'),
  (8, 8, 'Reality', 'Telugu', 'Family, Drama', 164, 'UA 16+', '2026-12-25', 'Kiran Abbavaram',
   'A young chef tries to keep a neighbourhood restaurant running while debts pile up at home. Keeping his family afloat may cost him his peace of mind.',
   'Kiran Abbavaram, Devika Bhatt, Annapurnamma, Ramesh Indira, Sai Kumar, R. Sarathkumar',
   'https://cdn.district.in/movies-assets/images/cinema/_Poster-c08a64d0-c0a8-11f1-9c93-2174d917f614.jpg?im=Resize,width=400',
   NULL,
   'X5hr2cT26ZA',
   '{"Kiran Abbavaram":"https://assetscdn1.paytm.com/images/cinema/kiran-abbavaram-161e5d30-e86e-11ef-b0cb-6f1a8f777f1f.jpg?im=Resize,width=184","Devika Bhatt":"https://cdn.district.in/movies-assets/images/cinema/cast-image-200x200%20-%202026-10-05T155606.604-38471510-c0a7-11f1-81e3-01446b87066d.png?im=Resize,width=184","Annapurnamma":"https://cdn.district.in/movies-assets/images/cinema/Annapurnamma-84784ab0-5349-11f1-aa6c-1be757dca935.jpg?im=Resize,width=184","Ramesh Indira":"https://cdn.district.in/movies-assets/images/cinema/Ramesh%20Indira-377dbe10-13b2-11f1-9d76-bb53aa2862f1.jpg?im=Resize,width=184","Sai Kumar":"https://assetscdn1.paytm.com/images/cinema/Sai-kumar-9717af40-f17a-11ee-beb4-85b7278f52c5.jpg?im=Resize,width=184","R. Sarathkumar":"https://cdn.district.in/movies-assets/images/cinema/sarta-ea176000-4baa-11f1-ab00-2bad8ba2a996.jpg?im=Resize,width=184"}'),
  (9, 9, 'Maatrubhumi: May War Rest in Peace', 'Hindi', 'War, Drama, Action', 154, 'UA 16+', '2026-12-04', 'Apoorva Lakhia',
   'In the heights of Ladakh, Indian soldiers face a dangerous standoff. The film follows their experiences in the Galwan Valley in June 2020.',
   'Salman Khan, Chitrangada Singh, Zeyn Shaw, Abhilash Chaudhary, Ankur Bhatia, Yashpal Sharma',
   'https://cdn.district.in/movies-assets/images/cinema/maatrubhumi-4351bfe0-e317-11f1-8f5c-63061ed68a3c.png?im=Resize,width=400',
   NULL,
   'fA8-gXDoAk8',
   '{"Salman Khan":"https://cdn.district.in/movies-assets/images/cinema/salman-khan-5e431400-d812-11ef-83bf-1dede4761f84.jpg?im=Resize,width=184","Chitrangada Singh":"https://assetscdn1.paytm.com/images/cinema/Chitra-539bb7e0-9580-11ed-b70a-8dadb86653a2.jpg?im=Resize,width=184","Zeyn Shaw":"https://assetscdn1.paytm.com/images/cinema/Zeyn-a7b337d0-5db8-11ee-83e8-038e1c9e99f4.jpg?im=Resize,width=184","Abhilash Chaudhary":"https://assetscdn1.paytm.com/images/cinema/Pi7-Image-Cropper31-51025330-533e-11f0-b5ac-292df05d45bd.jpeg?im=Resize,width=184","Ankur Bhatia":"https://assetscdn1.paytm.com/images/cinema/ankur-eebb7cc0-c220-11ed-bf6d-cf21c53dca12.jpg?im=Resize,width=184","Yashpal Sharma":"https://assetscdn1.paytm.com/images/cinema/Yashpal-Sharma-0dc68a70-a64e-11ef-b945-57c02e367648.jpg?im=Resize,width=184"}'),
  (10, 10, 'Moonwalk', 'Tamil', 'Musical, Comedy, Drama', 133, 'UA 16+', '2026-12-24', 'Manoj NS',
   'Choreographer Babootty has a step for every beat. An unpredictable young director and a chaotic film shoot leave him and his friends improvising offstage.',
   'Prabhu Deva, Aju Varghese, Arjun Ashokan, Sushmitha Nayak, Yogi Babu, Nishma Chengappa',
   'https://cdn.district.in/movies-assets/images/cinema/Moonwalk_Poster-f299b040-cf7f-11f0-874f-d1b6f1612fea.jpg?im=Resize,width=400',
   NULL,
   'c1YVm3jHwGI',
   '{"Prabhu Deva":"https://assetscdn1.paytm.com/images/cinema/MovieIcons/Prabhu-Deva.jpg?im=Resize,width=184","Aju Varghese":"https://assetscdn1.paytm.com/images/cinema/Aju-Varghese-83ca7790-9b5e-11ef-9067-ef53efb5db60.jpg?im=Resize,width=184","Arjun Ashokan":"https://assetscdn1.paytm.com/images/cinema/sshokan_c4ozug_c_fill%2Cw_200%2Ch_200-209e4bb0-c818-11ef-a259-4b3c6d26f4a9.jpg?im=Resize,width=184","Sushmitha Nayak":"https://cdn.district.in/movies-assets/images/cinema/Sushmitha%20Nayak-4d9828c0-13b2-11f1-8a1d-d984e13d4d0e.jpg?im=Resize,width=184","Yogi Babu":"https://assetscdn1.paytm.com/images/cinema/yogi-babu_1646029461-017c5530-a0f2-11ef-bcb4-756b1856d2eb.jpg?im=Resize,width=184","Nishma Chengappa":"https://cdn.district.in/movies-assets/images/cinema/Nishma%20Chengappa-e9c70330-cf81-11f0-9bc8-e734ae6ebbe4.png?im=Resize,width=184"}'),
  (11, 11, 'Anna from Mexico', 'Kannada', 'Action, Comedy, Drama', 138, 'UA 16+', '2026-12-24', 'Shankar Guru',
   'Annappa returns home determined to build a different life. He soon discovers that the trouble he left behind in Mexico has followed him back.',
   'Dhananjaya, Umashree, Rangayana Raghu, Sadhu Kokila, Poornachandra Mysore',
   'https://cdn.district.in/movies-assets/images/cinema/anna-from-maxico-a21edcb0-fe01-11f1-aba7-271433ac7106.jpg?im=Resize,width=400',
   NULL,
   'iR4BZa1fneQ',
   '{"Dhananjaya":"https://assetscdn1.paytm.com/images/cinema/Dhananjaya-746f5081-2acb-4dba-9774-ef3032de7101.jpg?im=Resize,width=184","Umashree":"https://assetscdn1.paytm.com/images/cinema/uma-2c1427e0-5069-11ed-accc-bda99c20e847.jpg?im=Resize,width=184","Rangayana Raghu":"https://assetscdn1.paytm.com/images/cinema/rangayana-raghu-f6c294d0-8f22-11ec-b243-558b2ce8ce0b.jpg?im=Resize,width=184","Sadhu Kokila":"https://assetscdn1.paytm.com/images/cinema/Stills/Anjaniputra-kannad/cast/Sadhu-Kokila.jpg?im=Resize,width=184","Poornachandra Mysore":"https://assetscdn1.paytm.com/images/cinema/Poornachandra-Mysore--fc1770c0-ea07-11ef-83e0-0fd4034de35b.jpg?im=Resize,width=184"}'),
  (12, 12, 'Love Bite', 'Tamil', 'Horror, Comedy', 143, 'UA 16+', '2026-12-18', 'Selvin Raj Xavier',
   'An attempted idol theft leaves Kadiyur overrun by zombies. Kathir and Amirtha race to get their neighbours to safety before the village falls silent.',
   'Santhanam, Aparna Das, Anandraj, Motta Rajendran, VTV Ganesh, Redin Kingsley',
   'https://cdn.district.in/movies-assets/images/cinema/love-bite-d9071c40-f78c-11f1-bc8f-5bd272f31d42.jpg?im=Resize,width=400',
   NULL,
   'k1tnE89PaxA',
   '{"Santhanam":"https://assetscdn1.paytm.com/images/cinema/santhanam-a229b360-d595-11ef-b0b4-a1004a37a2e8.jpg?im=Resize,width=184","Aparna Das":"https://assetscdn1.paytm.com/images/cinema/AparnaDas-229-33c08ac0-f3b5-11ed-b212-7bbea27a4ce9.jpg?im=Resize,width=184","Anandraj":"https://cdn.district.in/movies-assets/images/cinema/cast-image-200x200%20-%202026-11-03T231902.533-fd896f80-d7ae-11f1-a104-395e5da997d3.png?im=Resize,width=184","Motta Rajendran":"https://assetscdn1.paytm.com/images/cinema/Motta%20Rajendran-41dccab0-2258-11ef-96a9-cfd5d4e404b0.jpg?im=Resize,width=184","VTV Ganesh":"https://assetscdn1.paytm.com/images/cinema/VTV-Ganesh-19a1ee40-d65d-11ef-b0b4-a1004a37a2e8.jpg?im=Resize,width=184","Redin Kingsley":"https://assetscdn1.paytm.com/images/cinema/redin-db956c00-7536-11ed-b73d-dd421bb210f9.jpg?im=Resize,width=184"}')
on conflict do nothing;

-- Only retire known fictional records from an existing demo, never TMDB or staff imports.
update movies m set archived=true
from (values
  (1,'Raakh','Kabir Malhotra'), (2,'Dil Se Door','Tara Rao'),
  (3,'Orbit Zero','June Mori'), (4,'Gully XI','Sarvesh Gupta'),
  (5,'Neel','Meera Chandra'), (6,'Gold Rush','Riya Gupta'),
  (7,'Wild Sky','Amy Tanaka'), (8,'Baadal','Sahil Arora'),
  (9,'13th Floor','Mila Chen'), (10,'Vega','Sai Bala'),
  (11,'Kesar','Anjali Sharma'), (12,'Last Chorus','Eva James')
) old(id,title,director)
where exists(select 1 from demo_days)
  and (m.id,m.title,m.director)=(old.id,old.title,old.director)
  and m.tmdb_id is null and m.sample_screen is null;

-- Serialize with seat holds before checking references in a fresh snapshot.
select s.id from shows s join movies m on m.id=s.movie
where m.archived and s.starts>now() order by s.id for update of s;

-- Reissue only unused future demo slots. A stale seat link must never book another film.
-- Preserve every reservation, including expired holds and cancelled bookings.
with slots as (
  delete from shows s using movies old, movies film, demo_days d, generate_series(0,3) n(slot)
  where s.movie=old.id and old.archived and s.screen=old.id
    and film.sample_screen=s.screen and s.theatre<=11 and s.starts>now()
    and s.starts=(d.day+time '09:00'+(slot*230+((s.screen+s.theatre)%6)*10)*interval '1 minute') at time zone 'Asia/Kolkata'
    and not exists(select 1 from reservations r where r.showing=s.id)
    and not exists(select 1 from shows x where x.theatre=s.theatre and x.screen=s.screen
      and x.starts>s.starts and x.starts<s.starts+film.minutes*interval '1 minute')
  returning film.id as movie,s.theatre,s.screen,s.starts,s.price,s.layout,s.capacity,slot
)
insert into shows(movie,theatre,screen,starts,price,layout,capacity,format)
select movie,theatre,screen,starts,price,layout,capacity,
  case when screen=2 and slot in (1,3) then '3D'
       when screen in (1,2,4) and slot=2 then 'IMAX 2D'
       else '2D' end
from slots;
