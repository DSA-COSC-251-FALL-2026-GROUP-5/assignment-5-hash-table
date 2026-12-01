# Hashing

When we have a key $k$ of some type, we want to define a hash function
$h(k): K \rightarrow \mathbb{N}$.

Ideally, this hash function should distribute $k$ deterministically but
uniformly distributed across $\mathbb{N}$ (or some range in
$\mathbb{N}$).

# Open addressing

Suppose that we have $k_1$ and $k_2$ with $k_1 \neq k_2$ that has:

$$
h(k_1) = h(k_2)
$$

Essentially, we have a collision.

Open addressing specifies the procedure of determining the next hash
value when we get a collision.

Suppose that we insert at index determined by $g(k, i)$. Where $i$ is
the probe number. Essentially, imagine we have:
$k_0, k_1, \dots , k_i , \dots , k_n$ which all have the same hash.

We essentially say:

$$
g(k_0, i) = (h(k_0) + f(k_0, i)) \mod m
$$

Where $m$ is the capacity, and $f$ is the probing function.

When we do linear probing: $f(k_0, i) = i$.

When we do quadratic probing: $f(k_0, i) = i^2$

When we do double hashing: $f(k_0, i) = i \cdot h_2(k)$ with
$h_2(k) = c - (h_1(k) \mod m)$ for some prime $c$

## Faults in Open Addressing

Now let's suppose that we keep our hash table such that the load factor
$\alpha < 1$ (that's to say, there exists a null element in our hash
table for open addressing).

When we do probing, we ideally want the property where the entire domain
$\{0, 1, 2, ..., m - 1\}$ is reachable using $i \in \mathbb{N}$.

That's to say, the image of $g(k_0, i) = h(k_0) + f(k_0, i) \mod m$
should have the image $\{0, 1, 2, ..., m -1 \}$. Moreover, practically,
we should visit everything after $i \approx m$ (because we want the
chain to terminate after we reach the end).

For linear probing, it's easy to see that we will visit everything.

For quadratic probing, it is less obvious.

For double hashing, I assume it has something to do with choosing $m$ to
be prime in order to make it terminate.

So I guess actually, this isn't a requirement. We can even generalize
this idea for linear probing.

So I want to see whether for all functions
$f: \mathbb{N} -> \mathbb{N}$, $f(n) \mod m$ even have any cycles.

Suppose that we have discovered that for some $n_0$:

$$
f(n_0 + T) \mod m = f(n_0) \mod m
$$

Now, does that mean:

$$
f(n_0 + 1 + T) \mod m = f(n_0 + 1) \mod m
$$?

Actually, not really, but I guess it is true for recurrence relations.

For a quadratic function, we can express it as a recurrence relation:

$$
f(i) = i^2 = (i - 1 + 1)^2 = (i - 1)^2 + 2(i - 1) + 1 = f(i - 1)^2 + 2 f(i - 1) + 1
$$

## Periodicity of recurrence relation

Suppose that we have a recurrence relation in the form:

$$
a_n = f(a_{n - 1})
$$

With some $a_0$ known.

What is given is that, we have discovered that for some $n_0$:

$$
a_{n_0 + T} = f(a_{n_0})
$$

Now we want to use induction to prove that:

$$
a_{n + T} = f(a_{n})
$$

For all $n \geq n_0$ (for natural $n$ and $T$ of course).

Suppose that it holds for some $k$, that is:

$$
a_{k + T} = f(a_{k})
$$

Then for some $k + 1$:

$$
a_{k + 1 + T} = f(a_{k + T}) = f(f(a_{k})) = f(a_{k + 1})
$$

This completes the proof.

And for the case of the hash tables, we choose functions such that you
can write:

$$
a_{n} = f(a_{n - 1})
$$

But, what if you do it $\mod m$? Well, let's see. Let's say that we
choose a recursive variable $b_n$ which might not even be periodic, but
can be written:

$$
b_n = f(b_{n - 1})
$$

Now if we defined:

$$
a_n = b_n \mod m
$$

For any $b_n$, regardless of whether it's periodic, does it make $a_n$
automatically periodic? Actually, yes. Because, $a_n$ can only have $m$
values, but we're ranging $n$ over all values, thus, there has to be
some repetition (through the pigeonhole principle). And because $a_n$ I
think is still a recurrence relation. But apparently, for this to
happen, $f$ needs to preserve congruence.

We can say that $a_n$ has to be periodic.

So let's recap what we have.

We have shown that if we have $a_n = f(a_{n - 1})$, and we see that
after some period $T$, we see $a_{n_0 + T} = a_{n_0}$, then what we then
know is:

$$
a_{n + T} = a_{n}, \forall n \geq n_0
$$

Now what we need to show is that, given that $f$ preserves congruence,
if we have some $f$ such that:

$$
a \equiv b (\mod m) \implies f(a) \equiv f(b) (\mod m)
$$

### Congruence preserving property for linear functions

For linear functions, I think it's pretty easy to see that it preserves congruence preserves congruence.

$$
a \equiv b (\mod m) \implies a + c \equiv b + c (\mod m)
$$

Because, by definition, there exists some $k \in \mathbb{N}$ such that:

$$
a = km + b
$$

Then for some $c$:

$$
a + c = km + b + c
$$

Thus:

$$
a + c \equiv b + c (\mod m)
$$

Similarly, if we have some constant $d \in \mathbb{N}$:

$$
da = dkm + db
$$

And because $dk \in \mathbb{N}$ then:

$$
d a \equiv d b (\mod m)
$$

### Congruence preservation for quadratic functions

Suppose that we have a function $f(n) = n^2$.

Suppose that we also know that:

$$
a \equiv b (\mod m)
$$

This means that we know:

$$
a = km + b
$$

For some $k \in \mathbb{Z}$

Now what do we know about $a^2$?

$$
a^2 = (km + b)^2 = (km)^2 + 2kmb + b^2
$$

$$
a^2 = (k^2m + 2kb)m + b^2
$$

Because: $k^2 m + 2kb \in \mathbb{N}$, tihs means that:

$$
a^2 \equiv b^2 (\mod m)
$$

# Prove that any recurrence that preserves congruence mod m is periodic

So for now, our list of requirements is that:

- we have some recurrence relation:

$$
b(n) = g(b(n - 1))
$$

And we know what $b(n_0)$ is.

And now we decided to do:

$$
a(n) = b(n) \mod m
$$

What we want to show is that regardless of whether $b(n)$ is periodic, $a(n)$ is periodic.

And our plan to show is as follows:

- show that through the pigeonhole principle, there will be a pair of values in the naturals that map to the same thing (I think this is self-evident, because $a(n)$ as the image ${0, 1, ..., m}$, while our domain is $\mathbb{N}$)
- then show that $a(n)$ can be written as a recurrence relation

Our assumption is

So we already know that $b(n)$ is a recurrence relation:

$$
b(n) = g(b(n - 1))
$$

And we define $a(n)$:

$$
a(n) = b(n) \mod m
$$

Now if $g$ does preserve congruence, we would know:

$$
g(a(n - 1)) = g(b(n - 1)) \mod m = b(n) \mod m
$$

Thus:

$$
a(n) = g(a(n - 1))
$$

$a(n)$ is a recurrence relation.


# Why choose $m$ such that it's prime?

Well, let's use a weaker constraint.

Suppose that we're doing hopping like this:

$$
f(n) = (a n + b) \mod m
$$

Now what happened if we choose $a$ such that $\gcd (m, a) = 1$?

Well, what does that mean?

This means that $m$ and $a$ shares no prime factor. But what does that imply?

Well, there's like some theorem like:

$$
\exists a^* \in \mathbb{Z}: a a^* \equiv 1 (\mod m) \iff \gcd(a, m) = 1
$$

Why do we care about whether something has a modulo inverse?

Well, if something has something else that modulo it to equals 1, then I believe it means that $a$ multiplied by like all values of $k$ should be able to reach like, all of the range $\{0, 1, ..., m - 1\}$. Let's see. Yeah, we can construct such a thing.

If we have some $m' \in {0, 1, ..., m -1}$, and we want to find a value $k$ such that:

$$
k a \mod m = m'
$$

If we already know that $\gcd(a, m) = 1$, there there exists a $a^*$ such that:

$$
a a* \mod m = 1
$$

Thus, all you'd need to do is choose $k = a* m'$ to multiply it:

$$
a (a* m') \mod m = m'
$$

And since we're ranging $k$ all over $\mathbb{N}$, it would probably reach like everything.

Essentially, what we have is of the form:

$$
f(i) = a i + b \mod m
$$

When we have $\gcd (a, m) = 1$:

What we then know is that there exists an inverse $a*$ such that:

$$
a a* \mod m = 1
$$

And so, what we can then do is say, well, a rough upper bound would be, after you have traversed $2m$ hops, you should traverse all of $\{0, 1, \dots, m -1\}$. Maybe we can reduce that down all the way to $m$?

Ok so for double hashing, our probe function is:

$$
f(k, i) = h_1(k) + h_2(k) i
$$

Now we want $\gcd(h_2(k), m) = 1$, and we choose $m$ to be prime, so to guarantee this fact, does $h_2(k)$ have to be prime also?
