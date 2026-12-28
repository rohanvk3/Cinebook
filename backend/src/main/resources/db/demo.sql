insert into theatres(name,city,address) select * from (values
('Cinehouse Z Square','Kanpur','The Mall, Civil Lines'),('Regal South','Kanpur','W Block, Kidwai Nagar'),('Starline Cinemas','Kanpur','Rawatpur Crossing, Kakadeo'),
('Vista Galleria','Noida','Sector 18'),('Skyline Multiplex','Noida','Sector 62'),
('The Grand Cinema','Lucknow','Gomti Nagar'),('Silver Plaza','Lucknow','Hazratganj'),
('Capitol Cinemas','Delhi','Connaught Place'),('Acme Screens','Delhi','Saket'),
('Marina Cinemas','Mumbai','Bandra West'),('Orchid Cinemas','Bengaluru','Indiranagar')
 ) as sample where not exists (select 1 from demo_days) on conflict do nothing;
insert into screen_maps(theatre,screen,layout,capacity)
 select id,1,'11111111/11111111/11111111/11111111/11111111/11111111/111111/111111',60 from theatres where name='Regal South'
 on conflict do nothing;
-- Mark each generated day once so staff edits and removals survive restarts.
with days as (
 insert into demo_days(day) select (now() at time zone 'Asia/Kolkata')::date+d from generate_series(0,6) d
 on conflict do nothing returning day
), seeded as (
 insert into shows(movie,theatre,screen,starts,price,format,layout,capacity)
 select m.id,t.id,m.sample_screen,(days.day+time '09:00'+(slot*230+((m.sample_screen+t.id)%6)*10)*interval '1 minute') at time zone 'Asia/Kolkata',
 120+30*(t.id%3)+slot*40,case when m.sample_screen=2 and slot in (1,3) then '3D' when slot=2 and m.sample_screen in (1,2,4) then 'IMAX 2D' else '2D' end,coalesce(l.layout,'1111111111/1111111111/1111111111/1111111111/1111111111/1111111111/1111111111/1111111111'),coalesce(l.capacity,80)
 from movies m cross join theatres t cross join days cross join generate_series(0,3) slot left join screen_maps l on l.theatre=t.id and l.screen=m.sample_screen
 where m.sample_screen is not null and not m.archived and t.id<=11 and not exists (
 select from shows x join movies n on x.movie=n.id where x.theatre=t.id and x.screen=m.sample_screen
 and x.starts < (days.day+time '09:00'+(slot*230+((m.sample_screen+t.id)%6)*10+m.minutes)*interval '1 minute') at time zone 'Asia/Kolkata'
 and x.starts+n.minutes*interval '1 minute' > (days.day+time '09:00'+(slot*230+((m.sample_screen+t.id)%6)*10)*interval '1 minute') at time zone 'Asia/Kolkata')
 on conflict do nothing returning id,price,starts,theatre,movie,layout
), examples as (
 insert into reservations(id,customer,showing,expires,confirmed,labels,subtotal,fee)
 select gen_random_uuid(),u.id,s.id,now()+interval '5 minutes',now()-interval '1 hour',
 case when s.id%2=0 then 'D4, D5' else 'F6, F7, F8' end,
 (s.price+70)*(case when s.id%2=0 then 2 else 3 end),case when s.id%2=0 then 40 else 60 end
 from seeded s join users u on u.email='sample@cine.test'
 where s.layout='1111111111/1111111111/1111111111/1111111111/1111111111/1111111111/1111111111/1111111111' and s.movie in (select id from movies where sample_screen<=3) and s.starts>now() and (s.theatre=1 or s.id%7=0)
 returning id,showing,labels
)
insert into seats(showing,reservation,label)
select showing,id,unnest(string_to_array(labels,', ')) from examples;
